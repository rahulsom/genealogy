package com.github.rahulsom.genealogy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import org.checkerframework.dataflow.qual.SideEffectFree;
import org.jspecify.annotations.Nullable;

/** Singleton that stores data so multiple instances of NameDbUsa can be created. */
@Getter
public class DataUtil {

  static class Holder {
    private static final DataUtil instance = new DataUtil();
  }

  static DataUtil getInstance() {
    return Holder.instance;
  }

  /** A list of male names. */
  private final List<Name> maleNames = new ArrayList<>();

  /** A list of female names. */
  private final List<Name> femaleNames = new ArrayList<>();

  /** A list of last names. */
  private final List<LastName> lastNames = new ArrayList<>();

  private DataUtil() {
    processResource(
        "last.csv",
        new AbstractProcessor() {
          @Override
          public void processLine(String line, long index) {
            if (index > 0) {
              String[] parts = line.split(",");
              lastNames.add(
                  new LastName(
                      parts[0],
                      Double.parseDouble(parts[4]),
                      getDouble(parts[5]),
                      getDouble(parts[6]),
                      getDouble(parts[7]),
                      getDouble(parts[8]),
                      getDouble(parts[9]),
                      getDouble(parts[10])));
            }
          }
        });

    processResource(
        "dist.female.first",
        new AbstractProcessor() {
          @Override
          public void processLine(String line, long index) {
            String[] parts = line.split(" +");
            femaleNames.add(new Name(parts[0], Double.parseDouble(parts[2])));
          }
        });

    processResource(
        "dist.male.first",
        new AbstractProcessor() {
          @Override
          public void processLine(String line, long index) {
            String[] parts = line.split(" +");
            maleNames.add(new Name(parts[0], Double.parseDouble(parts[2])));
          }
        });
  }

  @SideEffectFree
  private static @Nullable Double getDouble(String string) {
    return string.matches("[0-9.]+") ? Double.parseDouble(string) : null;
  }

  /** Think of eachLineWithIndex() */
  private abstract static class AbstractProcessor {
    public abstract void processLine(String line, long index);
  }

  /**
   * Processes a given resource using provided closure
   *
   * @param resourceName resource to fetch from classpath
   * @param processor how to process the resource
   */
  private static void processResource(String resourceName, AbstractProcessor processor) {
    InputStream lastNameStream = NameDbUsa.class.getClassLoader().getResourceAsStream(resourceName);
    if (lastNameStream == null) {
      throw new RuntimeException("Could not find resource " + resourceName);
    }
    try (var reader = new BufferedReader(new InputStreamReader(lastNameStream))) {
      int index = 0;
      String line;
      while ((line = reader.readLine()) != null) {
        processor.processLine(line, index++);
      }
    } catch (IOException e) {
      throw new RuntimeException("Could not load resource " + resourceName, e);
    }
  }
}
