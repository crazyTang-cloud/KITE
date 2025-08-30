import os
from update.llm.rag_for_reaccept.chroma_indexer import LangChainMethodDiffIndexer
from typing import List, Tuple, Optional


class LangChainMethodDiffRetriever:
    def __init__(self,
                 persist_directory: str = r"D:\identification_update\update\llm\rag_for_reaccept\langchain_chroma_db",
                 openai_api_key: str = None):
        """
        Initialize LangChain-based retriever (using OpenAI embedding)

        Args:
            persist_directory: Database directory
            openai_api_key: OpenAI API key
        """
        self.indexer = LangChainMethodDiffIndexer(
            persist_directory=persist_directory,
            openai_api_key=openai_api_key
        )

    def retrieve_from_file(self, file_path: str, n_results: int = 3,
                           exclude_coordinates: Optional[Tuple[str, str, str]] = None) -> List[
        Tuple[str, str, str, float]]:
        """Read from file and retrieve similar samples"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            return self.retrieve_from_content(content, n_results, exclude_coordinates)

        except Exception as e:
            print(f"Failed to read file {file_path}: {e}")
            return []

    def retrieve_from_content(self, query_diff: str, n_results: int = 3,
                              exclude_coordinates: Optional[Tuple[str, str, str]] = None) -> List[
        Tuple[str, str, str, float]]:
        """Retrieve similar samples from content"""
        return self.indexer.search_similar(
            query_diff=query_diff,  # Use original content directly
            n_results=n_results,
            exclude_coordinates=exclude_coordinates
        )

    def retrieve_from_coordinates(self, project: str, commit: str, sample_id: str,
                                  n_results: int = 5) -> List[Tuple[str, str, str, float]]:
        """Retrieve similar samples based on coordinates"""
        content = self.indexer.get_sample_content(project, commit, sample_id)
        if not content:
            print(f"Sample not found: ({project}, {commit}, {sample_id})")
            return []

        return self.indexer.search_similar(
            query_diff=content,  # Use original content directly
            n_results=n_results,
            exclude_coordinates=(project, commit, sample_id)
        )

    def print_results(self, results: List[Tuple[str, str, str, float]],
                      query_info: str = ""):
        """Print retrieval results"""
        if not results:
            print("No similar samples found")
            return

        print(f"\n{query_info}")
        print("=" * 80)
        print(f"Found {len(results)} similar samples (using OpenAI embedding):")
        print("-" * 80)

        for i, (project, commit, sample_id, score) in enumerate(results, 1):
            print(f"{i}. Project: {project}")
            print(f"   Commit: {commit}")
            print(f"   Sample: {sample_id}")
            print(f"   Similarity: {score:.4f}")
            print(f"   Coordinates: ({project}, {commit}, {sample_id})")
            print("-" * 40)


def main():
    # Get OpenAI API key
    api_key = os.getenv('OPENAI_API_KEY')
    if not api_key:
        api_key = input("Please enter OpenAI API key: ").strip()

    retriever = LangChainMethodDiffRetriever(openai_api_key=api_key)

    # Test retrieval - Example: exclude specific sample
    test_content = """--- a/old_product.java
+++ b/new_product.java
@@ -1,41 +1,41 @@
-	public LinkedHashMap<String,S> process(final int max) throws IOException, CompoundNotFoundException {
+	public Map<String, S> process(final int max) throws IOException, CompoundNotFoundException {

 		if(closed){
 			throw new IOException("Cannot perform action: resource has been closed.");
 		}

-		LinkedHashMap<String,S> sequences = new LinkedHashMap<>();
+		Map<String, S> sequences = new LinkedHashMap<>();
 		int i=0;
 		while(true) {
 			if(max>0 && i>=max) break;
 			i++;
 			String seqString = genbankParser.getSequence(bufferedReader, 0);
 			//reached end of file?
 			if(seqString==null) break;
 			@SuppressWarnings("unchecked")
 			S sequence = (S) sequenceCreator.getSequence(seqString, 0);
 			GenericGenbankHeaderParser<S, C> genbankHeaderParser = genbankParser.getSequenceHeaderParser();			
 			genbankHeaderParser.parseHeader(genbankParser.getHeader(), sequence);			
 			String id = genbankHeaderParser.getAccession();
 			int version = genbankHeaderParser.getVersion();
 			String identifier = genbankHeaderParser.getIdentifier();
 			AccessionID accession = new AccessionID(id , DataSource.GENBANK, version, identifier);
 			sequence.setAccession(accession);

 			// add features to new sequence
 			genbankParser.getFeatures().values().stream()
 			.flatMap(List::stream)
 			.forEach(sequence::addFeature);

 			// add taxonomy ID to new sequence
 			List<DBReferenceInfo> dbQualifier = genbankParser.getDatabaseReferences().get("db_xref");
 			if (dbQualifier != null){
 				DBReferenceInfo q = dbQualifier.get(0);
 				sequence.setTaxonomy(new TaxonomyID(q.getDatabase()+":"+q.getId(), DataSource.GENBANK));
 			}

 			sequences.put(sequence.getAccession().getID(), sequence);
 		}

 		return sequences;
 	}
"""

    # You can specify sample coordinates to exclude here
    exclude_sample = ("biojava", "0f4983ccc4d72289ad6439e8351167b44a39e7e7", "1")  # Example coordinates

    print("Retrieving similar samples...")
    results = retriever.retrieve_from_content(
        test_content,
        n_results=3,
        exclude_coordinates=exclude_sample
    )
    retriever.print_results(results, "OpenAI embedding retrieval results")


if __name__ == "__main__":
    main()