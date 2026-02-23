package com.xgen.mongot.index.query;

import com.xgen.mongot.util.FieldPath;
import com.xgen.mongot.util.bson.parser.BsonDocumentBuilder;
import com.xgen.mongot.util.bson.parser.BsonParseContext;
import com.xgen.mongot.util.bson.parser.BsonParseException;
import com.xgen.mongot.util.bson.parser.DocumentParser;
import com.xgen.mongot.util.bson.parser.Encodable;
import com.xgen.mongot.util.bson.parser.Field;
import com.xgen.mongot.util.bson.parser.FieldPathField;
import org.bson.BsonString;
import org.bson.BsonDocument;
import org.bson.BsonType;
import org.bson.BsonValue;

public record ReturnScope(FieldPath path, CountMode countMode, Mode mode) implements Encodable {

  public enum CountMode {
    DEFAULT,
    ROOT;

    private static CountMode parse(BsonParseContext context, BsonValue value)
        throws BsonParseException {
      if (value.getBsonType() != BsonType.STRING) {
        return context.handleUnexpectedType("string", value.getBsonType());
      }
      String str = value.asString().getValue();
      return switch (str) {
        case "root" -> ROOT;
        default -> context.handleSemanticError(
            String.format("Invalid count mode '%s'. Supported values: 'root'", str));
      };
    }

    private static BsonValue encode(CountMode mode) {
      return switch (mode) {
        case ROOT -> new BsonString("root");
        case DEFAULT -> new BsonString("default");
      };
    }
  }

  public enum Mode {
    DEFAULT,
    ROOT;

    private static Mode parse(BsonParseContext context, BsonValue value)
        throws BsonParseException {
      if (value.getBsonType() != BsonType.STRING) {
        return context.handleUnexpectedType("string", value.getBsonType());
      }
      String str = value.asString().getValue();
      return switch (str) {
        case "root" -> ROOT;
        default -> context.handleSemanticError(
            String.format("Invalid mode '%s'. Supported values: 'root'", str));
      };
    }

    private static BsonValue encode(Mode mode) {
      return switch (mode) {
        case ROOT -> new BsonString("root");
        case DEFAULT -> new BsonString("default");
      };
    }
  }

  /** Convenience constructor defaulting countMode and mode to DEFAULT. */
  public ReturnScope(FieldPath path) {
    this(path, CountMode.DEFAULT, Mode.DEFAULT);
  }

  /** Convenience constructor defaulting mode to DEFAULT. */
  public ReturnScope(FieldPath path, CountMode countMode) {
    this(path, countMode, Mode.DEFAULT);
  }

  static final class Fields {
    static final Field.Required<FieldPath> PATH =
        Field.builder("path").classField(FieldPathField::parse, FieldPathField::encode).required();
    static final Field.WithDefault<CountMode> COUNT =
        Field.builder("count")
            .classField(CountMode::parse, CountMode::encode)
            .optional()
            .withDefault(CountMode.DEFAULT);
    static final Field.WithDefault<Mode> MODE =
        Field.builder("mode")
            .classField(Mode::parse, Mode::encode)
            .optional()
            .withDefault(Mode.DEFAULT);
  }

  public boolean isRootCount() {
    return countMode == CountMode.ROOT;
  }

  public boolean isRootMode() {
    return mode == Mode.ROOT;
  }

  @Override
  public BsonDocument toBson() {
    return BsonDocumentBuilder.builder()
        .field(Fields.PATH, this.path)
        .fieldOmitDefaultValue(Fields.COUNT, this.countMode)
        .fieldOmitDefaultValue(Fields.MODE, this.mode)
        .build();
  }

  public static ReturnScope fromBson(DocumentParser parser) throws BsonParseException {
    return new ReturnScope(
        parser.getField(Fields.PATH).unwrap(),
        parser.getField(Fields.COUNT).unwrap(),
        parser.getField(Fields.MODE).unwrap());
  }
}
