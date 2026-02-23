package com.xgen.mongot.index.query;

import static com.xgen.testing.BsonDeserializationTestSuite.fromRootDocument;
import static com.xgen.testing.BsonSerializationTestSuite.fromEncodable;

import com.google.common.collect.ImmutableList;
import com.xgen.mongot.index.query.counts.Count;
import com.xgen.mongot.index.query.sort.MongotSortField;
import com.xgen.mongot.index.query.sort.Sort;
import com.xgen.mongot.index.query.sort.UserFieldSortOptions;
import com.xgen.mongot.util.FieldPath;
import com.xgen.testing.BsonDeserializationTestSuite;
import com.xgen.testing.BsonSerializationTestSuite;
import com.xgen.testing.mongot.index.query.CollectorQueryBuilder;
import com.xgen.testing.mongot.index.query.collectors.CollectorBuilder;
import com.xgen.testing.mongot.index.query.collectors.FacetDefinitionBuilder;
import com.xgen.testing.mongot.index.query.counts.CountBuilder;
import com.xgen.testing.mongot.index.query.highlights.UnresolvedHighlightBuilder;
import com.xgen.testing.mongot.index.query.operators.OperatorBuilder;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import org.bson.BsonDateTime;
import org.bson.BsonDouble;
import org.bson.BsonInt32;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses(
    value = {
      CollectorQueryTest.TestDeserialization.class,
      CollectorQueryTest.TestSerialization.class
    })
public class CollectorQueryTest {
  @RunWith(Parameterized.class)
  public static class TestDeserialization {
    private static final String SUITE_NAME = "collector-query-deserialization";
    private static final BsonDeserializationTestSuite<Query> TEST_SUITE =
        fromRootDocument("src/test/unit/resources/index/query/", SUITE_NAME, SearchQuery::fromBson);

    private final BsonDeserializationTestSuite.TestSpecWrapper<Query> testSpec;

    public TestDeserialization(BsonDeserializationTestSuite.TestSpecWrapper<Query> testSpec) {
      this.testSpec = testSpec;
    }

    /** Test data. */
    @Parameterized.Parameters(name = "{0}")
    public static Iterable<BsonDeserializationTestSuite.TestSpecWrapper<Query>> data() {
      return TEST_SUITE.withExamples(
          simple(),
          explicitIndex(),
          withHighlights(),
          withCount(),
          withReturnStoredSource(),
          withReturnStoredSourceAndReturnScope(),
          withReturnScopeCountRoot(),
          withScoreDetails(),
          withTracking(),
          withSearchNodePreference(),
          withReturnScopeModeRoot());
    }

    @Test
    public void runTest() throws Exception {
      TEST_SUITE.runTest(this.testSpec);
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> simple() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "simple",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string()
                                  .numBuckets(5)
                                  .path("director")
                                  .build(),
                              "ratingFacet",
                              FacetDefinitionBuilder.numeric()
                                  .boundaries(List.of(new BsonInt32(1), new BsonInt32(2)))
                                  .path("rating")
                                  .build()))
                      .build())
              .returnStoredSource(false)
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> explicitIndex() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "explicit index",
          CollectorQueryBuilder.builder()
              .index("my-index")
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string()
                                  .numBuckets(5)
                                  .path("director")
                                  .build()))
                      .build())
              .returnStoredSource(false)
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> withHighlights() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with highlights",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string().path("director").build()))
                      .build())
              .highlight(UnresolvedHighlightBuilder.builder().path("review").build())
              .returnStoredSource(false)
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> withCount() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with count",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string().path("director").build()))
                      .build())
              .count(CountBuilder.builder().type(Count.Type.TOTAL).threshold(5000).build())
              .returnStoredSource(false)
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> withReturnStoredSource() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with explicit returnStoredSource",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string().path("director").build()))
                      .build())
              .returnStoredSource(true)
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query>
        withReturnStoredSourceAndReturnScope() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with explicit returnStoredSource and returnScope",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string().path("director").build()))
                      .build())
              .returnStoredSource(true)
              .returnScope(new ReturnScope(FieldPath.parse("my-scope")))
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> withReturnScopeCountRoot() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with returnScope count root",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string().path("director").build()))
                      .build())
              .returnStoredSource(true)
              .returnScope(
                  new ReturnScope(
                      FieldPath.parse("branches.branchCRD"), ReturnScope.CountMode.ROOT))
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> withScoreDetails() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with explicit scoreDetails",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string().path("director").build()))
                      .build())
              .returnStoredSource(false)
              .scoreDetails(true)
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> withTracking() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with tracking",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string()
                                  .numBuckets(5)
                                  .path("director")
                                  .build(),
                              "ratingFacet",
                              FacetDefinitionBuilder.numeric()
                                  .boundaries(List.of(new BsonInt32(1), new BsonInt32(2)))
                                  .path("rating")
                                  .build()))
                      .build())
              .returnStoredSource(false)
              .tracking(new Tracking("baz"))
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> withSearchNodePreference() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with searchNodePreference",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string()
                                  .numBuckets(5)
                                  .path("director")
                                  .build(),
                              "ratingFacet",
                              FacetDefinitionBuilder.numeric()
                                  .boundaries(List.of(new BsonInt32(1), new BsonInt32(2)))
                                  .path("rating")
                                  .build()))
                      .build())
              .returnStoredSource(false)
              .build());
    }

    private static BsonDeserializationTestSuite.ValidSpec<Query> withReturnScopeModeRoot() {
      return BsonDeserializationTestSuite.TestSpec.valid(
          "with returnScope mode root and sort",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(
                          OperatorBuilder.text()
                              .path("branches.branchCRD")
                              .query("123")
                              .build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string().path("director").build()))
                      .build())
              .returnStoredSource(true)
              .sort(
                  new Sort(
                      ImmutableList.of(
                          new MongotSortField(
                              FieldPath.parse("branches.start_date"),
                              UserFieldSortOptions.DEFAULT_ASC))))
              .returnScope(
                  new ReturnScope(
                      FieldPath.parse("branches"),
                      ReturnScope.CountMode.DEFAULT,
                      ReturnScope.Mode.ROOT))
              .build());
    }
  }

  @RunWith(Parameterized.class)
  public static class TestSerialization {
    private static final String SUITE_NAME = "collector-query-serialization";
    private static final BsonSerializationTestSuite<Query> TEST_SUITE =
        fromEncodable("src/test/unit/resources/index/query/", SUITE_NAME);

    private final BsonSerializationTestSuite.TestSpec<Query> testSpec;

    public TestSerialization(BsonSerializationTestSuite.TestSpec<Query> testSpec) {
      this.testSpec = testSpec;
    }

    @Parameterized.Parameters(name = "{0}")
    public static Iterable<BsonSerializationTestSuite.TestSpec<Query>> data() {
      return List.of(collectorQuery());
    }

    @Test
    public void runTest() throws Exception {
      TEST_SUITE.runTest(this.testSpec);
    }

    private static BsonSerializationTestSuite.TestSpec<Query> collectorQuery() {
      return BsonSerializationTestSuite.TestSpec.create(
          "collector-query",
          CollectorQueryBuilder.builder()
              .collector(
                  CollectorBuilder.facet()
                      .operator(OperatorBuilder.text().path("review").query("good").build())
                      .facetDefinitions(
                          Map.of(
                              "directorFacet",
                              FacetDefinitionBuilder.string()
                                  .numBuckets(50)
                                  .path("director")
                                  .build(),
                              "ratingFacet",
                              FacetDefinitionBuilder.numeric()
                                  .boundaries(List.of(new BsonDouble(1.12), new BsonDouble(2.64)))
                                  .path("rating")
                                  .build(),
                              "eventFacet",
                              FacetDefinitionBuilder.date()
                                  .boundaries(
                                      List.of(
                                          new BsonDateTime(
                                              new Calendar.Builder()
                                                  .setDate(2020, Calendar.MAY, 8)
                                                  .setTimeOfDay(12, 11, 0, 0)
                                                  .setTimeZone(TimeZone.getTimeZone("UTC"))
                                                  .build()
                                                  .getTimeInMillis()),
                                          new BsonDateTime(
                                              new Calendar.Builder()
                                                  .setDate(2021, Calendar.MAY, 8)
                                                  .setTimeOfDay(12, 11, 0, 0)
                                                  .setTimeZone(TimeZone.getTimeZone("UTC"))
                                                  .build()
                                                  .getTimeInMillis())))
                                  .path("start")
                                  .build()))
                      .build())
              .index("my-index")
              .count(CountBuilder.builder().type(Count.Type.TOTAL).build())
              .highlight(UnresolvedHighlightBuilder.builder().path("my-path").build())
              .returnStoredSource(true)
              .concurrent(true)
              .scoreDetails(true)
              .tracking(new Tracking("par"))
              .returnScope(new ReturnScope(FieldPath.parse("my-scope")))
              .build());
    }
  }
}
