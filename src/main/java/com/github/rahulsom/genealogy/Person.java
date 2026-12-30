package com.github.rahulsom.genealogy;

import lombok.Builder;
import org.jspecify.annotations.Nullable;

/**
 * Created by rahulsomasunderam on 5/31/14.
 *
 * <p>The builder leaves each unset component {@code null}.
 *
 * @param firstName The person's first name.
 * @param lastName The person's last name.
 * @param race The person's race.
 * @param gender The person's gender.
 */
@Builder
public record Person(
    @Nullable String firstName,
    @Nullable String lastName,
    @Nullable Race race,
    @Nullable String gender) {}
