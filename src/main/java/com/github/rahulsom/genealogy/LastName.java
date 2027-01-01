package com.github.rahulsom.genealogy;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import lombok.*;
import org.checkerframework.dataflow.qual.Pure;
import org.jspecify.annotations.Nullable;

/** Represents a Lastname */
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class LastName extends Name {
  private static final double MAX_PERCENT = 100.0d;

  /** The percentage of people with this last name who are white. */
  private final Double percentWhite;

  /** The percentage of people with this last name who are black. */
  private final Double percentBlack;

  /** The percentage of people with this last name who are Asian or Pacific Islander. */
  private final Double percentAsianOrPacificIslander;

  /** The percentage of people with this last name who are Alaskan or Native American. */
  private final Double percentAlaskanOrNativeAmerican;

  /** The percentage of people with this last name who are of mixed race. */
  private final Double percentMixedRace;

  /** The percentage of people with this last name who are Hispanic. */
  private final Double percentHispanic;

  /**
   * Creates a LastName.
   *
   * @param value The name
   * @param cumulativeProbability The cumulative probability of the name
   * @param percentWhite The percentage of people with this last name who are white
   * @param percentBlack The percentage of people with this last name who are black
   * @param percentAsianOrPacificIslander The percentage of people with this last name who are Asian
   *     or Pacific Islander
   * @param percentAlaskanOrNativeAmerican The percentage of people with this last name who are
   *     Alaskan or Native American
   * @param percentMixedRace The percentage of people with this last name who are of mixed race
   * @param percentHispanic The percentage of people with this last name who are Hispanic
   */
  public LastName(
      String value,
      Double cumulativeProbability,
      @Nullable Double percentWhite,
      @Nullable Double percentBlack,
      @Nullable Double percentAsianOrPacificIslander,
      @Nullable Double percentAlaskanOrNativeAmerican,
      @Nullable Double percentMixedRace,
      @Nullable Double percentHispanic) {
    super(value, cumulativeProbability);
    var accountedRace = new AtomicReference<>(0.0d);
    var unaccountedRaces = new AtomicReference<>(0);
    accountForRace(percentWhite, unaccountedRaces, accountedRace);
    accountForRace(percentBlack, unaccountedRaces, accountedRace);
    accountForRace(percentAsianOrPacificIslander, unaccountedRaces, accountedRace);
    accountForRace(percentAlaskanOrNativeAmerican, unaccountedRaces, accountedRace);
    accountForRace(percentMixedRace, unaccountedRaces, accountedRace);
    accountForRace(percentHispanic, unaccountedRaces, accountedRace);

    this.percentWhite = updateIfNull(accountedRace, unaccountedRaces, percentWhite);
    this.percentBlack = updateIfNull(accountedRace, unaccountedRaces, percentBlack);
    this.percentAsianOrPacificIslander =
        updateIfNull(accountedRace, unaccountedRaces, percentAsianOrPacificIslander);
    this.percentAlaskanOrNativeAmerican =
        updateIfNull(accountedRace, unaccountedRaces, percentAlaskanOrNativeAmerican);
    this.percentMixedRace = updateIfNull(accountedRace, unaccountedRaces, percentMixedRace);
    this.percentHispanic = updateIfNull(accountedRace, unaccountedRaces, percentHispanic);
  }

  private Double updateIfNull(
      AtomicReference<Double> accountedRace,
      AtomicReference<Integer> unaccountedRaces,
      @Nullable Double percentForRace) {
    return Optional.ofNullable(percentForRace)
        .orElseGet(() -> (MAX_PERCENT - accountedRace.get()) / unaccountedRaces.get());
  }

  private static void accountForRace(
      @Nullable Double percentForRace,
      AtomicReference<Integer> unaccountedRaces,
      AtomicReference<Double> accountedRace) {
    if (percentForRace == null) {
      unaccountedRaces.set(unaccountedRaces.get() + 1);
    } else {
      accountedRace.set(accountedRace.get() + percentForRace);
    }
  }

  /**
   * Gets a race based on a probability.
   *
   * @param raceProbability A probability from 0 (inclusive) to 1 (exclusive)
   * @return The race
   */
  @Pure
  public Race getRace(double raceProbability) {
    double racePercentile = raceProbability * MAX_PERCENT;
    Object[][] data = {
      {Race.White, percentWhite},
      {Race.Black, percentBlack},
      {Race.AsianOrPacificIslander, percentAsianOrPacificIslander},
      {Race.AlaskanOrNativeAmerican, percentAlaskanOrNativeAmerican},
      {Race.MixedRace, percentMixedRace},
      {Race.Hispanic, percentHispanic}
    };

    double cumulative = 0.0d;
    for (Object[] entry : data) {
      cumulative += (Double) entry[1];
      if (cumulative > racePercentile) {
        return (Race) entry[0];
      }
    }
    return (Race) data[0][0];
  }
}
