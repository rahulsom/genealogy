package com.github.rahulsom.genealogy;

import lombok.Builder;
import org.checkerframework.dataflow.qual.Pure;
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
    @Pure @Nullable String firstName,
    @Pure @Nullable String lastName,
    @Pure @Nullable Race race,
    @Pure @Nullable String gender) {}
