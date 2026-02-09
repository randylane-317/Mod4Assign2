import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Exercise21_03 {

  public static void main(String[] args) throws Exception {
    if (args.length != 1) {
      System.out.println("Usage: java Exercise21_03 <JavaSourceFile>");
      return;
    }

    String filename = args[0];

    List<String> lines;
    try {
      lines = Files.readAllLines(Paths.get(filename));
    } catch (IOException e) {
      System.out.println("File " + filename + " does not exist");
      return;
    }

    System.out.println("The program is");
    for (String line : lines) {
      System.out.println(line);
    }

    // Join content for parsing
    StringBuilder sb = new StringBuilder();
    for (String line : lines) {
      sb.append(line).append('\n');
    }

    int count = countKeywordsIgnoringCommentsAndStrings(sb.toString());
    System.out.println("The number of keywords in the program is " + count);
  }

  public static int countKeywordsIgnoringCommentsAndStrings(String source) {
    String[] keywordString = {
      "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
      "class", "const", "continue", "default", "do", "double", "else", "enum",
      "extends", "for", "final", "finally", "float", "goto", "if", "implements",
      "import", "instanceof", "int", "interface", "long", "native", "new",
      "package", "private", "protected", "public", "return", "short", "static",
      "strictfp", "super", "switch", "synchronized", "this", "throw", "throws",
      "transient", "try", "void", "volatile", "while", "true", "false", "null"
    };

    Set<String> keywordSet = new HashSet<>(Arrays.asList(keywordString));

    final int NORMAL = 0;
    final int LINE_COMMENT = 1;
    final int BLOCK_COMMENT = 2;
    final int STRING = 3;
    final int CHAR = 4;

    int state = NORMAL;
    int count = 0;

    StringBuilder token = new StringBuilder();

    char[] chars = source.toCharArray();

    for (int i = 0; i < chars.length; i++) {
      char c = chars[i];

      if (state != NORMAL) {
        // if we enter comment/string/char, any current token ends
        if (token.length() > 0) {
          String word = token.toString();
          if (keywordSet.contains(word)) count++;
          token.setLength(0);
        }
      }

      if (state == NORMAL) {
        // Detect comment starts
        if (c == '/' && i + 1 < chars.length) {
          char next = chars[i + 1];
          if (next == '/') {
            // end current token
            if (token.length() > 0) {
              String word = token.toString();
              if (keywordSet.contains(word)) count++;
              token.setLength(0);
            }
            state = LINE_COMMENT;
            i++; // consume second '/'
            continue;
          } else if (next == '*') {
            if (token.length() > 0) {
              String word = token.toString();
              if (keywordSet.contains(word)) count++;
              token.setLength(0);
            }
            state = BLOCK_COMMENT;
            i++; // consume '*'
            continue;
          }
        }

        if (c == '"') {
          if (token.length() > 0) {
            String word = token.toString();
            if (keywordSet.contains(word)) count++;
            token.setLength(0);
          }
          state = STRING;
          continue;
        }

        if (c == '\'') {
          if (token.length() > 0) {
            String word = token.toString();
            if (keywordSet.contains(word)) count++;
            token.setLength(0);
          }
          state = CHAR;
          continue;
        }

        // identifiers
        if (token.length() == 0) {
          if (Character.isJavaIdentifierStart(c)) {
            token.append(c);
          }
        } else {
          if (Character.isJavaIdentifierPart(c)) {
            token.append(c);
          } else {
            String word = token.toString();
            if (keywordSet.contains(word)) count++;
            token.setLength(0);

            if (Character.isJavaIdentifierStart(c)) {
              token.append(c);
            }
          }
        }
      }

      else if (state == LINE_COMMENT) {
        if (c == '\n') {
          state = NORMAL;
        }
      }

      else if (state == BLOCK_COMMENT) {
        if (c == '*' && i + 1 < chars.length && chars[i + 1] == '/') {
          state = NORMAL;
          i++; 
        }
      }

      else if (state == STRING) {
        if (c == '\\' && i + 1 < chars.length) {
          // escape sequence inside string, skip next char
          i++;
        } else if (c == '"') {
          state = NORMAL;
        }
      }

      else if (state == CHAR) {
        if (c == '\\' && i + 1 < chars.length) {
          i++;
        } else if (c == '\'') {
          state = NORMAL;
        }
      }
    }
    if (state == NORMAL && token.length() > 0) {
      String word = token.toString();
      if (keywordSet.contains(word)) count++;
    }

    return count;
  }
}