import os
import hashlib
from typing import List, Tuple, Optional
from langchain_community.vectorstores import Chroma
from langchain_openai import OpenAIEmbeddings
from langchain.schema import Document
import time


class LangChainMethodDiffIndexer:
    def __init__(self,
                 persist_directory: str = r"D:\identification_update\update\llm\rag_for_reaccept\langchain_chroma_db",
                 openai_api_key: str = None,
                 collection_name: str = "method_diff_products"):

        self.persist_directory = persist_directory
        self.collection_name = collection_name

        if not openai_api_key:
            openai_api_key = os.getenv('OPENAI_API_KEY')
            if not openai_api_key:
                raise ValueError("OpenAI API key is required. Please set OPENAI_API_KEY environment variable or pass it directly")

        self.embeddings = OpenAIEmbeddings(openai_api_key=openai_api_key)

        self.vectorstore = None
        self._initialize_vectorstore()

    def _initialize_vectorstore(self):
        try:
            if os.path.exists(self.persist_directory):
                self.vectorstore = Chroma(
                    persist_directory=self.persist_directory,
                    embedding_function=self.embeddings,
                    collection_name=self.collection_name
                )
                # print(f"Loaded existing database with {len(self.vectorstore.get()['ids'])} documents")
            else:
                # Create new database
                self.vectorstore = Chroma(
                    persist_directory=self.persist_directory,
                    embedding_function=self.embeddings,
                    collection_name=self.collection_name
                )
                print("Created new vector database")
        except Exception as e:
            print(f"Failed to initialize vector store: {e}")
            # Create new database as fallback
            self.vectorstore = Chroma(
                persist_directory=self.persist_directory,
                embedding_function=self.embeddings,
                collection_name=self.collection_name
            )

    def _generate_doc_id(self, project: str, commit: str, sample_id: str) -> str:
        """Generate unique document ID"""
        return f"{project}_{commit}_{sample_id}"

    def index_all_samples(self, base_dir: str, batch_size: int = 50):

        project_list =  ['accumulo', 'acs-aem-commons', 'activemq-artemis', 'Activiti', 'alluxio',
                         'AmazeFileManager', 'ambari', 'ambry', 'androidplot', 'apex-core', 'apiman',
                         'armeria', 'atlasdb', 'atomix', 'audiveris', 'autopsy', 'aws-sdk-java', 'azkaban',
                         'azure-sdk-for-java', 'ballerina-lang', 'basex', 'bazel', 'beam', 'biojava', 'bisq',
                         'bitcoinj', 'bonecp', 'BoofCV', 'bookkeeper', 'brave', 'buck', 'Bukkit', 'cache2k',
                         'cactoos', 'calcite', 'californium', 'camel', 'cas', 'cascading', 'cassandra', 'cdap',
                         'che', 'checkstyle', 'Chronicle-Engine', 'Chronicle-Map', 'Chronicle-Queue', 'cloudstack',
                         'cogcomp-nlp', 'commons-collections', 'commons-io', 'commons-lang', 'core', 'CorfuDB',
                         'couchbase-lite-android', 'crawljax', 'cron-utils', 'cucumber-jvm', 'curator',
                         'cyclops-integration', 'dataverse', 'datumbox-framework', 'dddlib', 'DependencyCheck',
                         'disconf', 'drill', 'drools', 'DSpace', 'eclim', 'eclipse.jdt.ls', 'ehcache3', 'EhViewer',
                         'elassandra', 'elki', 'epublib', 'error-prone', 'ExoPlayer', 'feilong-core', 'ff4j', 'flink',
                         'floodlight', 'flume', 'flyway', 'focus-android', 'freedomotic', 'fresco', 'gatk', 'genie',
                         'geode', 'GeoGig', 'geoserver', 'GeoSpark', 'geotools', 'gephi', 'giraph', 'gitblit', 'glassfish',
                         'graal', 'grakn', 'graylog2-server', 'gridgain', 'grpc-java', 'guacamole-client', 'guava', 'h-store',
                         'h2o-2', 'h2o-3', 'hapi-fhir', 'hazelcast', 'hbase-indexer', 'hector', 'hibernate-search',
                         'hibernate-validator', 'hive', 'Hive2Hive', 'hppc', 'htm.java', 'httpcomponents-client',
                         'HugeCollections-OLD', 'ignite', 'igv', 'imagej', 'incubator-druid', 'incubator-dubbo',
                         'incubator-heron', 'incubator-pinot', 'influxdb-java', 'isis', 'jacoco', 'janusgraph',
                         'java-docs-samples', 'java-sdk', 'java-tron', 'javaewah', 'javamelody', 'jclouds', 'jdom',
                         'jena', 'jenkins', 'jersey', 'jetcd', 'jetty.project', 'jfreechart', 'jib', 'jmeter-plugins',
                         'jnativehook', 'jolokia', 'JSAT', 'kaa', 'kafka', 'killbill', 'knowledge', 'kylo', 'latke',
                         'lenskit', 'librec', 'litho', 'logging-log4j2', 'lucene-solr', 'mahout', 'Mapper', 'memcached-session-manager',
                         'metasfresh', 'metron', 'mina', 'mockito', 'mssql-jdbc', 'mucommander', 'mule', 'mybatis-plus', 'nd4j', 'neo4j',
                         'netty', 'neuroph', 'ngrinder', 'nifi', 'nomulus', 'nuls', 'nutch', 'nutz', 'objectify', 'okhttp', 'onebusaway-android', 'onos', 'oozie', 'open-liberty', 'opencensus-java', 'opengrok', 'OpenID-Connect-Java-Spring-Server', 'openj9', 'openjdk', 'openmrs-core', 'opennlp', 'OpenTripPlanner', 'oshi', 'osmdroid', 'osmosis', 'pdfbox', 'Peergos', 'pentaho-platform', 'picard', 'pig', 'pinpoint', 'platform_dalvik', 'platform_frameworks_support', 'pmd', 'poi', 'powermock', 'pravega', 'Priam', 'psi-probe', 'pulsar', 'quill', 'realm-java', 'rest.li', 'Resteasy', 'restfb', 'restheart', 'RoaringBitmap', 'robolectric', 'rome', 'rsocket-java', 'RxJava', 'RxNetty', 'sakai', 'SecurityShepherd', 'selenium', 'servo', 'shiro', 'smarthome', 'smile', 'solo', 'speedment', 'sphinx4', 'SpongeAPI', 'Spout', 'spring', 'spring-cloud-sleuth', 'spring-data-jpa', 'spring-data-redis', 'spring-data-solr', 'spring-framework', 'spring-integration', 'spring-security-saml', 'springside4', 'sqoop', 'stag-java', 'storm', 'Strata', 'strimzi-kafka-operator', 'symphony', 'tablesaw', 'teammates', 'teavm', 'Terasology', 'testng', 'threetenbp', 'thumbnailator', 'tika', 'tink', 'tlaplus', 'TLS-Attacker', 'TomP2P', 'twilio-java', 'Universal-G-Code-Sender', 'UniversalMediaServer', 'usergrid', 'vespa', 'voldemort', 'voltdb', 'waffle', 'wicket', 'wildfly', 'XChange', 'xwiki-platform', 'yago3', 'YCSB', 'zipkin', 'zookeeper', 'zxing']


        documents = []
        total_samples = 0
        processed_samples = 0

        print("Starting to traverse all samples...")

        for project in project_list:
            dir_path = os.path.join(base_dir, project)
            if not os.path.exists(dir_path):
                print(f"Directory does not exist: {dir_path}")
                continue

            print(f"Processing project: {project}")

            commit_dirs = [d for d in os.listdir(dir_path) if os.path.isdir(os.path.join(dir_path, d))]

            for commit in commit_dirs:
                commit_path = os.path.join(dir_path, commit)
                if not os.path.isdir(commit_path):
                    continue

                sample_dirs = [d for d in os.listdir(commit_path) if os.path.isdir(os.path.join(commit_path, d))]

                for sample_id in sample_dirs:
                    total_samples += 1
                    sample_path = os.path.join(commit_path, sample_id)
                    if not os.path.isdir(sample_path):
                        continue

                    method_diff_product_path = os.path.join(sample_path, "method_diff_product.diff")

                    try:
                        with open(method_diff_product_path, 'r', encoding='utf-8') as f:
                            method_diff_product = f.read()

                        # Use original content directly without any preprocessing
                        doc_id = self._generate_doc_id(project, commit, sample_id)

                        # Create LangChain Document object
                        doc = Document(
                            page_content=method_diff_product,
                            metadata={
                                "doc_id": doc_id,
                                "project": project,
                                "commit": commit,
                                "sample_id": sample_id,
                                "file_path": method_diff_product_path,
                                "content_length": len(method_diff_product),
                                "content_hash": hashlib.md5(method_diff_product.encode('utf-8')).hexdigest()
                            }
                        )

                        documents.append(doc)
                        processed_samples += 1

                        # Add documents in batches
                        if len(documents) >= batch_size:
                            self._add_documents_batch(documents)
                            documents.clear()
                            print(f"Processed {processed_samples} samples...")
                            # OpenAI API rate limiting: add delay
                            time.sleep(1)

                    except Exception as e:
                        print(f"Failed to process file {method_diff_product_path}: {e}")
                        continue

        # Process remaining documents
        if documents:
            self._add_documents_batch(documents)

        print(f"Indexing completed!")
        print(f"Total processed {processed_samples}/{total_samples} samples")
        print(f"Total documents in database: {len(self.vectorstore.get()['ids'])}")

        # Persist database
        self.vectorstore.persist()
        print("Database persisted")

    def _add_documents_batch(self, documents: List[Document], max_retries: int = 3):
        """Add documents in batches with retry mechanism"""
        for attempt in range(max_retries):
            try:
                # Generate unique IDs
                ids = [doc.metadata["doc_id"] for doc in documents]

                # Check for duplicate IDs and skip them
                existing_ids = set(self.vectorstore.get()['ids'])
                new_documents = []
                new_ids = []

                for doc, doc_id in zip(documents, ids):
                    if doc_id not in existing_ids:
                        new_documents.append(doc)
                        new_ids.append(doc_id)

                if new_documents:
                    self.vectorstore.add_documents(documents=new_documents, ids=new_ids)
                    print(f"Successfully added {len(new_documents)} new documents")
                else:
                    print("All documents already exist, skipping addition")

                return

            except Exception as e:
                print(f"Batch addition failed (attempt {attempt + 1}/{max_retries}): {e}")

                if attempt < max_retries - 1:
                    wait_time = 2 ** attempt
                    print(f"Waiting {wait_time} seconds before retry...")
                    time.sleep(wait_time)
                else:
                    print("Batch addition finally failed, trying individual addition...")
                    self._add_documents_individually(documents)

    def _add_documents_individually(self, documents: List[Document]):
        """Add documents individually"""
        existing_ids = set(self.vectorstore.get()['ids'])
        success_count = 0

        for doc in documents:
            try:
                doc_id = doc.metadata["doc_id"]
                if doc_id not in existing_ids:
                    self.vectorstore.add_documents(documents=[doc], ids=[doc_id])
                    success_count += 1
                    existing_ids.add(doc_id)
            except Exception as e:
                print(f"Failed to add individual document {doc.metadata['doc_id']}: {e}")

        print(f"Individual addition completed, successfully added {success_count} documents")

    def search_similar(self, query_diff: str, n_results: int = 5,
                       exclude_coordinates: Optional[Tuple[str, str, str]] = None) -> List[Tuple[str, str, str, float]]:
        """
        Search for similar method_diff_product

        Args:
            query_diff: Query method_diff_product content
            n_results: Number of results to return
            exclude_coordinates: Coordinates to exclude (project, commit, sample_id)

        Returns:
            List of (project, commit, sample_id, similarity_score)
        """
        if not query_diff.strip():
            print("Query content is empty")
            return []

        try:
            # Use LangChain's similarity_search_with_score method
            search_n = n_results + 10 if exclude_coordinates else n_results
            search_n = min(search_n, len(self.vectorstore.get()['ids']))

            results = self.vectorstore.similarity_search_with_score(
                query=query_diff,  # Use original query content directly
                k=search_n
            )

            similar_samples = []

            for doc, score in results:
                metadata = doc.metadata

                # Manually exclude specified coordinates
                if exclude_coordinates:
                    current_coords = (metadata['project'], metadata['commit'])
                    if current_coords == (exclude_coordinates[0], exclude_coordinates[1]):
                        continue

                # LangChain returns distance, convert to similarity
                similarity_score = 1 / (1 + score) if score > 0 else 1.0

                similar_samples.append((
                    metadata['project'],
                    metadata['commit'],
                    metadata['sample_id'],
                    similarity_score
                ))

                if len(similar_samples) >= n_results:
                    break

            return similar_samples

        except Exception as e:
            print(f"Search failed: {e}")
            return []

    def get_sample_content(self, project: str, commit: str, sample_id: str) -> Optional[str]:
        """Get content of specified sample"""
        doc_id = self._generate_doc_id(project, commit, sample_id)

        try:
            # Use metadata filtering to find document
            results = self.vectorstore.get(where={"doc_id": doc_id})

            if results['documents']:
                return results['documents'][0]
            return None

        except Exception as e:
            print(f"Failed to get sample content: {e}")
            return None

    def get_collection_info(self):
        """Get collection information"""
        try:
            all_data = self.vectorstore.get()
            count = len(all_data['ids'])
            print(f"Total documents in database: {count}")

            if count > 0:
                print("\nSample data:")
                for i in range(min(3, count)):
                    doc_id = all_data['ids'][i]
                    metadata = all_data['metadatas'][i]
                    content = all_data['documents'][i]

                    print(f"ID: {doc_id}")
                    print(f"Coordinates: ({metadata['project']}, {metadata['commit']}, {metadata['sample_id']})")
                    print(f"Content length: {metadata.get('content_length', 'N/A')} characters")
                    print(f"Content preview: {content[:200]}...")
                    print("-" * 50)

        except Exception as e:
            print(f"Failed to get collection information: {e}")


def main():
    base_dir = r"D:\identification_update\update\llm\rag_for_reaccept\Reaccept_train"

    api_key = os.getenv('OPENAI_API_KEY')
    if not api_key:
        api_key = input("Please enter OpenAI API key: ").strip()

    indexer = LangChainMethodDiffIndexer(
        persist_directory=r"D:\identification_update\update\llm\rag_for_reaccept\chroma_db",
        openai_api_key=api_key
    )

    indexer.index_all_samples(base_dir)

    indexer.get_collection_info()


if __name__ == "__main__":
    main()