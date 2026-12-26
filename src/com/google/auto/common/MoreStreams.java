package com.google.auto.common;

import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;

/* loaded from: classes.dex */
public final class MoreStreams {
    public static <T> Collector<T, ?, ImmutableList<T>> toImmutableList() {
        Collector list;
        Collector<T, ?, ImmutableList<T>> collectingAndThen;
        list = Collectors.toList();
        collectingAndThen = Collectors.collectingAndThen(list, new Function() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda5
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ImmutableList.copyOf((Collection) obj);
            }
        });
        return collectingAndThen;
    }

    public static <T> Collector<T, ?, ImmutableSet<T>> toImmutableSet() {
        Collector list;
        Collector<T, ?, ImmutableSet<T>> collectingAndThen;
        list = Collectors.toList();
        collectingAndThen = Collectors.collectingAndThen(list, new Function() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda4
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ImmutableSet.copyOf((Collection) obj);
            }
        });
        return collectingAndThen;
    }

    public static <T, K, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableMap(final Function<? super T, K> function, final Function<? super T, V> function2) {
        Collector of;
        Collector<T, ?, ImmutableMap<K, V>> mapping;
        Function function3 = new Function() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda6
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return MoreStreams.lambda$toImmutableMap$0(function, function2, obj);
            }
        };
        of = Collector.of(new Supplier() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda7
            @Override // java.util.function.Supplier
            public final Object get() {
                return ImmutableMap.builder();
            }
        }, new BiConsumer() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda8
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ((ImmutableMap.Builder) obj).put((Map.Entry) obj2);
            }
        }, new BinaryOperator() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda9
            @Override // java.util.function.BiFunction
            public final Object apply(Object obj, Object obj2) {
                ImmutableMap.Builder putAll;
                putAll = ((ImmutableMap.Builder) obj).putAll(((ImmutableMap.Builder) obj2).build());
                return putAll;
            }
        }, new MoreStreams$$ExternalSyntheticLambda10(), new Collector.Characteristics[0]);
        mapping = Collectors.mapping(function3, of);
        return mapping;
    }

    static /* synthetic */ Map.Entry lambda$toImmutableMap$0(Function function, Function function2, Object obj) {
        Object apply;
        Object apply2;
        apply = function.apply(obj);
        apply2 = function2.apply(obj);
        return Maps.immutableEntry(apply, apply2);
    }

    public static <T, K, V> Collector<T, ?, ImmutableBiMap<K, V>> toImmutableBiMap(final Function<? super T, K> function, final Function<? super T, V> function2) {
        Collector of;
        Collector<T, ?, ImmutableBiMap<K, V>> mapping;
        Function function3 = new Function() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda11
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return MoreStreams.lambda$toImmutableBiMap$3(function, function2, obj);
            }
        };
        of = Collector.of(new Supplier() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda12
            @Override // java.util.function.Supplier
            public final Object get() {
                return ImmutableBiMap.builder();
            }
        }, new BiConsumer() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda13
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ((ImmutableBiMap.Builder) obj).put((Map.Entry) obj2);
            }
        }, new BinaryOperator() { // from class: com.google.auto.common.MoreStreams$$ExternalSyntheticLambda14
            @Override // java.util.function.BiFunction
            public final Object apply(Object obj, Object obj2) {
                ImmutableBiMap.Builder putAll;
                putAll = ((ImmutableBiMap.Builder) obj).putAll((Map) ((ImmutableBiMap.Builder) obj2).build());
                return putAll;
            }
        }, new MoreStreams$$ExternalSyntheticLambda15(), new Collector.Characteristics[0]);
        mapping = Collectors.mapping(function3, of);
        return mapping;
    }

    static /* synthetic */ Map.Entry lambda$toImmutableBiMap$3(Function function, Function function2, Object obj) {
        Object apply;
        Object apply2;
        apply = function.apply(obj);
        apply2 = function2.apply(obj);
        return Maps.immutableEntry(apply, apply2);
    }

    private MoreStreams() {
    }
}
