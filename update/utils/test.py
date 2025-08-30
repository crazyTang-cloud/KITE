import re


def extract_old_version_imports(text):
    """
    提取【Old Version Import Statements】和【New Version Import Statements】之间的内容
    并删除其中的[DELETE]标签
    """
    # 第一步：提取中间夹着的内容
    pattern = r'【Old Version Import Statements】[\s\S]*?--+([\s\S]*?)【New Version Import Statements】'

    match = re.search(pattern, text)

    if match:
        content = match.group(1).strip()

        # 第二步：删除[DELETE]标签
        # 这个正则会匹配并删除 " [DELETE]" 或 "; [DELETE]" 等形式
        content = re.sub(r'\s*\[DELETE\]', '', content)

        return content
    else:
        return ""


# 测试
if __name__ == "__main__":
    input_text = """
================================================================================
Single-file JAVA Import Statement Change Analysis Report
================================================================================
File: ta4j/src/test/java/eu/verdelhan/ta4j/TimeSeriesTest.java
Old commit: 865a75e9dbb05070c6b8828b458c73eb82d9cf0b
New commit: 202b255813119ae8005f42e3e936af80efa9493c

File status: Modified file

Import statement change statistics:
  Added[ADD]: 5 imports
  Deleted[DELETE]: 4 imports
  Unchanged: 9 imports

Added imports:
  + java.time.Duration
  + java.time.Period
  + java.time.ZoneId
  + java.time.ZonedDateTime
  + java.time.format.DateTimeFormatter

Deleted imports:
  - org.joda.time.DateTime
  - org.joda.time.Period
  - org.joda.time.format.DateTimeFormat
  - org.joda.time.format.DateTimeFormatter

【Old Version Import Statements】
--------------------------------------------------
Static imports:
  import static org.junit.Assert;

Regular imports:
  import eu.verdelhan.ta4j.Order.OrderType;
  import eu.verdelhan.ta4j.mocks.MockTick;
  import eu.verdelhan.ta4j.mocks.MockTimeSeries;
  import eu.verdelhan.ta4j.trading.rules.FixedRule;
  import java.util.LinkedList;
  import java.util.List;
  import org.joda.time.DateTime; [DELETE]
  import org.joda.time.Period; [DELETE]
  import org.joda.time.format.DateTimeFormat; [DELETE]
  import org.joda.time.format.DateTimeFormatter; [DELETE]
  import org.junit.Before;
  import org.junit.Test;

【New Version Import Statements】
--------------------------------------------------
Static imports:
  import static org.junit.Assert;

Regular imports:
  import eu.verdelhan.ta4j.Order.OrderType;
  import eu.verdelhan.ta4j.mocks.MockTick;
  import eu.verdelhan.ta4j.mocks.MockTimeSeries;
  import eu.verdelhan.ta4j.trading.rules.FixedRule;
  import java.time.Duration; [ADD]
  import java.time.Period; [ADD]
  import java.time.ZoneId; [ADD]
  import java.time.ZonedDateTime; [ADD]
  import java.time.format.DateTimeFormatter; [ADD]
  import java.util.LinkedList;
  import java.util.List;
  import org.junit.Before;
  import org.junit.Test;
    """

    result = extract_old_version_imports(input_text)
    print("提取的内容：")
    print(result)