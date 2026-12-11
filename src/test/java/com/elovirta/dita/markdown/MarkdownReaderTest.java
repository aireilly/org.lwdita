package com.elovirta.dita.markdown;

import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;

import com.elovirta.dita.utils.AbstractReaderTest;
import com.elovirta.dita.utils.TestErrorHandler;
import com.vladsch.flexmark.ext.yaml.front.matter.YamlFrontMatterExtension;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.xml.sax.*;
import org.xml.sax.helpers.XMLFilterImpl;

public class MarkdownReaderTest extends AbstractReaderTest {

  private XMLReader r = new MarkdownReader();

  @Override
  public XMLReader getReader() {
    return r;
  }

  @Override
  public String getExp() {
    return "dita/";
  }

  @Override
  public String getSrc() {
    return "markdown/";
  }

  @ParameterizedTest
  @ValueSource(
    strings = {
      "abbreviation.md",
      "related_links.md",
      "related_links_class.md",
      "related_links_case.md",
      "related_links_title.md",
      "related_links_concept.md",
      "related_links_reference.md",
      "related_links_raw.md",
      "related_links_footnote.md",
      "related_links_refdef.md",
      "related_links_raw_misplaced.md",
      "related_links_raw_body_after.md",
      "related_links_raw_twice.md",
      "related_links_nested.md",
      "related_links_prose.md",
      "related_links_followed_by_section.md",
      "admonition.md",
      "body_attributes.md",
      "codeblock.md",
      "comment.md",
      "conkeyref.md",
      "conref.md",
      "dl.md",
      "entity.md",
      "entity_characters.md",
      "escape.md",
      "footnote.md",
      "header.md",
      "header_attributes.md",
      "html.md",
      "html_unsupported.md",
      "image-size.md",
      "image.md",
      "inline.md",
      "inline_extended.md",
      "jekyll.md",
      "keyref.md",
      "keys.md",
      "linebreak.md",
      "link.md",
      "missing_root_header.md",
      "missing_root_header_with_yaml.md",
      "multiple_top_level.md",
      "note.md",
      "ol.md",
      "quote.md",
      "short.md",
      "shortdesc.md",
      "table-width.md",
      "table.md",
      "task/task_choicetable.md",
      "taskTight.md",
      "testBOM.md",
      "testNoBOM.md",
      "ul.md",
      "yaml.md",
      //            "pandoc_header.md",
      "schema/concept.md",
      "schema/core.md",
      "schema/example.md",
      "schema/extended.md",
      "schema/reference.md",
      "schema/task.md",
      "schema/topic.md",
    }
  )
  public void test(String file) throws Exception {
    run(file);
  }

  @ParameterizedTest
  @CsvSource(
    {
      "task/task_choices_implicit.md,md/task/task_choices.dita",
      "task/task_choicetable_implicit.md,task/task_choicetable.dita",
      "task/task_substeps_implicit.md,task/task_substeps.dita",
    }
  )
  public void testImplicit(String src, String exp) throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-choices", true);
    reader.setFeature("http://lwdita.org/sax/features/implicit-choicetable", true);
    reader.setFeature("http://lwdita.org/sax/features/implicit-substeps", true);

    run(getSrc() + src, getExp() + exp);
  }

  @Test
  public void testRelatedLinksCustomTitles() throws Exception {
    reader.setProperty("http://lwdita.org/sax/properties/related-links-titles", List.of("see also"));
    assertEquals(List.of("see also"), reader.getProperty("http://lwdita.org/sax/properties/related-links-titles"));

    run(getSrc() + "related_links_custom_title.md", getExp() + "related_links_custom_title.dita");
  }

  @Test
  public void testRelatedLinksTitlesDisabled() throws Exception {
    reader.setProperty("http://lwdita.org/sax/properties/related-links-titles", List.of());

    run(getSrc() + "related_links_disabled.md", getExp() + "related_links_disabled.dita");
  }

  @Test
  public void testRelatedLinksInImplicitTask() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);

    run(getSrc() + "task/task_related_links.md", getExp() + "task/task_related_links.dita");
  }

  @Test
  public void testRelatedLinksIgnoredInMdita() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/mdita", true);

    run(getSrc() + "related_links.md", getExp() + "related_links_mdita.dita");
  }

  @Test
  public void testImplicitTaskSections() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);

    run(getSrc() + "task/task_default_titles.md", getExp() + "task/task_default_titles.dita");
  }

  @Test
  public void testImplicitTaskSectionsWithProcedure() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);

    run(getSrc() + "task/task_procedure_marker.md", getExp() + "task/task_procedure_marker.dita");
  }

  @Test
  public void testImplicitTaskSectionsWithProcedureAndResultList() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);

    run(
      getSrc() + "task/task_procedure_marker_result_list.md",
      getExp() + "task/task_procedure_marker_result_list.dita"
    );
  }

  // A reader feature must survive $schema selecting the parser: the schema owns
  // the flavor, not the behavior flags configured on the reader.
  @Test
  public void testImplicitTaskSectionsWithSchema() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);

    run(getSrc() + "schema/task_sections.md", getExp() + "schema/task_sections.dita");
  }

  // A reader property must survive $schema selecting the parser.
  @Test
  public void testImplicitTaskSectionsCustomTitlesWithSchema() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);
    reader.setProperty("http://lwdita.org/sax/properties/implicit-task-sections/steps", List.of("vorgehensweise"));

    run(getSrc() + "schema/task_custom_steps.md", getExp() + "schema/task_custom_steps.dita");
  }

  // $schema owns the flavor: it must not be overridden by reader features.
  @Test
  public void testSchemaWinsOverReaderProfileFeature() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/mdita-core-profile", true);

    run(getSrc() + "schema/task.md", getExp() + "schema/task.dita");
  }

  // Admonitions must work the same whether the topic type comes from $schema or a
  // .task class: same format, so the same block syntax.
  @Test
  public void testAdmonitionWithSchema() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);

    run(getSrc() + "schema/admonition.md", getExp() + "schema/admonition.dita");
  }

  @Test
  public void testImplicitTaskSectionsCustomTitles() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);
    reader.setProperty("http://lwdita.org/sax/properties/implicit-task-sections/prereq", List.of("voraussetzungen"));
    reader.setProperty("http://lwdita.org/sax/properties/implicit-task-sections/result", List.of("ergebnis"));

    run(getSrc() + "task/task_custom_titles.md", getExp() + "task/task_custom_titles.dita");
  }

  @Test
  public void testImplicitTaskSectionsCustomStepsTitle() throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/implicit-task-sections", true);
    reader.setProperty("http://lwdita.org/sax/properties/implicit-task-sections/steps", List.of("vorgehensweise"));

    run(getSrc() + "task/task_custom_steps.md", getExp() + "task/task_custom_steps.dita");
  }

  @ParameterizedTest
  @CsvSource(
    {
      "concept.md,md/concept.dita",
      "reference.md,md/reference.dita",
      "task.md,md/task.dita",
      "taskOneStep.md,md/taskOneStep.dita",
      "multiple_top_level_specialized.md,md/multiple_top_level_specialized.dita",
      "task/task_choices.md,md/task/task_choices.dita",
    }
  )
  public void testShortdescFromTypedTitleTopics(String src, String exp) throws Exception {
    run(getSrc() + src, getExp() + exp);
  }

  // In a concept or a reference, an unclassed ## opens a <section> in the body, the way an
  // author building the same topic in an XML editor would.
  @ParameterizedTest
  @ValueSource(
    strings = {
      "concept_sections.md", "reference_sections.md", "schema/concept_sections.md", "schema/reference_sections.md",
    }
  )
  public void testSectionFromHeadingInTypedTopic(String file) throws Exception {
    run(file);
  }

  // DITA sections do not nest, so a ### under a ## section is an error, not a nested topic.
  @Test
  public void testNestedSectionInTypedTopicFails() {
    final SAXException e = assertThrows(SAXException.class, () -> parse("concept_nested_section.md"));
    assertEquals(
      "\"### Detail\" can't go here: DITA sections don't nest. Make it a \"##\" section, or move it to its own topic.",
      rootMessage(e)
    );
  }

  // A {.section} heading at the level of a heading that already opened a nested topic is still an
  // error in a generic topic, and the message names both headings.
  @Test
  public void testSectionAfterNestedTopicFails() {
    final SAXException e = assertThrows(SAXException.class, () -> parse("invalid_section_header.md"));
    assertEquals(
      "\"## A.2 {.section}\" can't be a section here: \"## A.1\" above it opened a nested topic. " +
      "Add {.section} to \"## A.1\", or remove it from \"## A.2\".",
      rootMessage(e)
    );
  }

  /** Message of the innermost cause, which is where the renderer's ParseException ends up. */
  private static String rootMessage(Throwable e) {
    Throwable t = e;
    while (t.getCause() != null && t.getCause() != t) {
      t = t.getCause();
    }
    return t.getMessage();
  }

  private void parse(String file) throws Exception {
    reader.setContentHandler(new XMLFilterImpl());
    try (final InputStream in = getClass().getResourceAsStream("/" + getSrc() + file)) {
      reader.parse(new InputSource(in));
    }
  }

  @Test
  public void testShortdescFromTypedTitle() throws Exception {
    run(getSrc() + "shortdesc_typed_title.md", getExp() + "shortdesc_typed_title.dita");
  }

  @Test
  public void testNoShortdescFromUntypedTitle() throws Exception {
    run(getSrc() + "shortdesc_untyped_title.md", getExp() + "shortdesc_untyped_title.dita");
  }

  @Test
  public void testTaskContextWithOl() throws Exception {
    run(getSrc() + "task/task_context_with_ol.md", getExp() + "task/task_context_with_ol.dita");
  }

  @Test
  public void testTaskContextWithUl() throws Exception {
    run(getSrc() + "task/task_context_with_ul.md", getExp() + "task/task_context_with_ul.dita");
  }

  @ParameterizedTest
  @ValueSource(strings = { "dita_block.md", "dita_block_unsupported.md", "dita_inline.md" })
  public void test_rawDITA(String file) throws Exception {
    reader.setFeature("http://lwdita.org/sax/features/raw-dita", true);

    run(file);
  }

  @ParameterizedTest
  @ValueSource(
    strings = {
      "map/map.md",
      "map/map_ol.md",
      "map/map_reltable.md",
      "map/map_title.md",
      "map/map_topichead.md",
      "map/map_without_title.md",
      "map/map_yaml.md",
    }
  )
  public void test_map(String file) throws Exception {
    run(file);
  }

  @ParameterizedTest
  @ValueSource(strings = { "missing_root_header.md", "missing_root_header_with_yaml.md" })
  public void test_missingHeader(String file) throws Exception {
    reader =
      new MarkdownReader(
        new MutableDataSet()
          .set(Parser.EXTENSIONS, singletonList(YamlFrontMatterExtension.create()))
          .set(DitaRenderer.FIX_ROOT_HEADING, true)
          .set(DitaRenderer.ID_FROM_YAML, true)
      );
    final TestErrorHandler errorHandler = new TestErrorHandler();
    reader.setErrorHandler(errorHandler);

    run(getSrc() + file, getExp() + "wiki/" + file.replaceAll("\\.md$", ".dita"));

    assertEquals(1, errorHandler.warnings.size());
    var act = errorHandler.warnings.get(0);
    assertEquals(1, act.getLineNumber());
    assertEquals(1, act.getColumnNumber());
    assertEquals("classpath:/markdown/" + file, act.getSystemId());
    assertEquals("Document content doesn't start with heading", act.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = { "missing_root_header.md", "missing_root_header_with_yaml.md" })
  public void test_missingHeader_wiki(String file) throws Exception {
    reader =
      new MarkdownReader(
        new MutableDataSet()
          .set(Parser.EXTENSIONS, singletonList(YamlFrontMatterExtension.create()))
          .set(DitaRenderer.ID_FROM_YAML, true)
          .set(DitaRenderer.WIKI, true)
      );
    final TestErrorHandler errorHandler = new TestErrorHandler();
    reader.setErrorHandler(errorHandler);

    run(getSrc() + file, getExp() + "wiki/" + file.replaceAll("\\.md$", ".dita"));

    assertEquals(0, errorHandler.warnings.size());
  }

  @ParameterizedTest
  @ValueSource(strings = { "missing_root_header.md", "missing_root_header_with_yaml.md" })
  public void test_emptyHeader(String file) throws Exception {
    reader = new MarkdownReader();
    final TestErrorHandler errorHandler = new TestErrorHandler();
    reader.setErrorHandler(errorHandler);

    run(file);

    assertEquals(1, errorHandler.warnings.size());
    final SAXParseException e = errorHandler.warnings.get(0);
    assertEquals("Document content doesn't start with heading", e.getMessage());
    assertEquals("classpath:/markdown/" + file, e.getSystemId());
    assertNull(e.getPublicId());
    assertEquals(1, e.getLineNumber());
    assertEquals(1, e.getColumnNumber());
  }

  @Test
  public void test_schemaParseFailure() throws Exception {
    final XMLReader reader = getReader();
    reader.setContentHandler(new XMLFilterImpl());
    final TestErrorHandler errorHandler = new TestErrorHandler();
    reader.setErrorHandler(errorHandler);

    try (final InputStream in = getClass().getResourceAsStream("/markdown/schema/unrecognized.md")) {
      final InputSource input = new InputSource(in);
      input.setSystemId("classpath:///schema/unrecognized.md");
      reader.parse(input);
    }

    assertEquals(1, errorHandler.errors.size());
    final SAXParseException act = errorHandler.errors.get(0);
    assertNull(act.getPublicId());
    assertEquals("classpath:///schema/unrecognized.md", act.getSystemId());
    assertEquals(2, act.getLineNumber());
    assertEquals(56, act.getColumnNumber());
  }

  @Test
  public void test_schemaParseFailure_withoutErrorHandler() throws Exception {
    final XMLReader reader = getReader();
    reader.setContentHandler(new XMLFilterImpl());

    try (final InputStream in = getClass().getResourceAsStream("/" + getSrc() + "schema/unrecognized.md")) {
      final InputSource input = new InputSource(in);
      input.setSystemId("classpath:///schema/unrecognized.md");
      reader.parse(input);
    }
  }

  @ParameterizedTest
  @ValueSource(strings = { "invalid_header.md" })
  public void test_fail(String file) {
    assertThrows(
      SAXException.class,
      () -> {
        final String input = "/" + getSrc() + file;
        try (final InputStream in = getClass().getResourceAsStream(input)) {
          final InputSource i = new InputSource(in);
          reader.parse(i);
        }
      }
    );
  }

  @ParameterizedTest
  @CsvSource({ "markdown/testBOM.md, UTF-8", "markdown/testNoBOM.md, UTF-8", "markdown/testNoBOM.md, ISO-8859-1" })
  public void getMarkdownContent_url(String input, String encoding) throws Exception {
    final URL in = getClass().getResource("/" + input);
    final InputSource i = new InputSource(in.toString());
    i.setEncoding(encoding);
    final char[] act = new MarkdownReader().getMarkdownContent(i);
    assertEquals('W', act[0]);
  }

  @ParameterizedTest
  @CsvSource({ "/markdown/testBOM.md, UTF-8", "/markdown/testNoBOM.md, UTF-8", "/markdown/testNoBOM.md, ISO-8859-1" })
  public void getMarkdownContent_byteStream(String input, String encoding) throws Exception {
    try (InputStream in = getClass().getResourceAsStream(input)) {
      final InputSource i = new InputSource(in);
      i.setEncoding(encoding);
      final char[] act = new MarkdownReader().getMarkdownContent(i);
      assertEquals('W', act[0]);
    }
  }

  @ParameterizedTest
  @CsvSource({ "/markdown/testBOM.md, UTF-8", "/markdown/testNoBOM.md, UTF-8", "/markdown/testNoBOM.md, ISO-8859-1" })
  public void getMarkdownContent_characterStream(String input, String encoding) throws Exception {
    try (
      InputStream in = getClass().getResourceAsStream(input);
      Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)
    ) {
      final InputSource i = new InputSource(r);
      i.setEncoding(encoding);
      final char[] act = new MarkdownReader().getMarkdownContent(i);
      assertEquals('W', act[0]);
    }
  }

  @Test
  public void testLocator() throws IOException, SAXException {
    testLocatorParsing(
      Arrays.asList(
        new Event("startDocument", 1, 1),
        new Event("startElement", "topic", 1, 1),
        new Event("startElement", "title", 1, 1),
        new Event("characters", "Shortdesc", 1, 1),
        new Event("endElement", "title", 1, 1),
        new Event("startElement", "body", 1, 1),
        new Event("startElement", "p", 3, 1),
        new Event("characters", "Shortdesc.", 3, 1),
        new Event("endElement", "p", 3, 1),
        new Event("startElement", "p", 5, 1),
        new Event("characters", "Paragraph.", 5, 1),
        new Event("endElement", "p", 5, 1),
        new Event("endElement", "body", 5, 1),
        new Event("endElement", "topic", 5, 1),
        new Event("endDocument", 5, 1)
      ),
      "shortdesc.md"
    );
  }

  @Test
  public void taskOneStep() throws IOException, SAXException {
    testLocatorParsing(
      Arrays.asList(
        new Event("startDocument", 1, 1),
        new Event("startElement", "task", 1, 1),
        new Event("startElement", "title", 1, 1),
        new Event("characters", "Task", 1, 1),
        new Event("endElement", "title", 1, 1),
        new Event("startElement", "shortdesc", 3, 1),
        new Event("characters", "Context", 3, 1),
        new Event("endElement", "shortdesc", 3, 1),
        new Event("startElement", "taskbody", 1, 1),
        new Event("startElement", "steps", 5, 1),
        new Event("startElement", "step", 5, 1),
        new Event("startElement", "cmd", 5, 5),
        new Event("characters", "Command", 5, 5),
        new Event("endElement", "cmd", 5, 5),
        new Event("startElement", "info", 7, 5),
        new Event("startElement", "p", 7, 5),
        new Event("characters", "Info.", 7, 5),
        new Event("endElement", "p", 7, 5),
        new Event("endElement", "info", 7, 5),
        new Event("endElement", "step", 7, 5),
        new Event("endElement", "steps", 7, 5),
        new Event("endElement", "taskbody", 7, 5),
        new Event("endElement", "task", 7, 5),
        new Event("endDocument", 7, 5)
      ),
      "taskOneStep.md"
    );
  }

  @Test
  public void testHtmlLocator() throws IOException, SAXException {
    testLocatorParsing(
      Arrays.asList(
        new Event("startDocument", 1, 1),
        new Event("startElement", "topic", 1, 1),
        new Event("startElement", "title", 1, 1),
        new Event("characters", "HTML Block", 1, 1),
        new Event("endElement", "title", 1, 1),
        new Event("startElement", "body", 1, 1),
        new Event("startElement", "p", 3, 1),
        new Event("characters", "Plain ", 3, 1),
        new Event("startElement", "b", 3, 7),
        new Event("startElement", "i", 3, 10),
        new Event("characters", "paragraph", 3, 10),
        new Event("endElement", "i", 3, 22),
        new Event("endElement", "b", 3, 26),
        new Event("characters", ".", 3, 26),
        new Event("endElement", "p", 3, 26),
        new Event("startElement", "p", 5, 1),
        new Event("characters", "HTML paragraph.", 5, 1),
        new Event("endElement", "p", 5, 1),
        new Event("startElement", "p", 7, 1),
        new Event("characters", "Novice content.", 7, 1),
        new Event("endElement", "p", 7, 1),
        new Event("startElement", "p", 9, 1),
        new Event("startElement", "video", 9, 1),
        new Event("endElement", "video", 9, 54),
        new Event("endElement", "p", 9, 54),
        new Event("endElement", "body", 9, 54),
        new Event("endElement", "topic", 9, 54),
        new Event("endDocument", 9, 54)
      ),
      "html.md"
    );
  }

  @ParameterizedTest
  @ValueSource(
    strings = {
      "---\n$schema: urn:test\n",
      "---\r\n$schema: urn:test\r\n",
      "---\n$schema:  urn:test  \n",
      "---\n$schema: \"urn:test\"\n",
      "---\n$schema: 'urn:test'\n",
    }
  )
  public void getSchema(String data) throws SAXParseException {
    final MarkdownReader markdownReader = new MarkdownReader();
    final InputSource input = new InputSource("file:/foo/bar.md");

    final Map.Entry<URI, Locator> act = markdownReader.getSchema(data.toCharArray(), input);

    assertEquals(URI.create("urn:test"), act.getKey());
  }

  @ParameterizedTest
  @ValueSource(strings = { "---\n$schema: urn: test\n", "---\r\n$schema: urn: test\r\n" })
  public void getSchema_failure(String data) {
    final InputSource input = new InputSource("file:/foo/bar.md");

    try {
      ((MarkdownReader) reader).getSchema(data.toCharArray(), input);
      fail();
    } catch (SAXParseException e) {
      assertNull(e.getPublicId());
      assertEquals("file:/foo/bar.md", e.getSystemId());
      assertEquals(2, e.getLineNumber());
      assertEquals(19, e.getColumnNumber());
    }
  }
}
