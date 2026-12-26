package com.google.common.collect;

import com.anthonynsimon.url.URL$$ExternalSyntheticApiModelOutline0;
import com.google.common.base.Optional;
import com.google.common.base.Optional$$ExternalSyntheticApiModelOutline0;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;
import com.google.common.io.MoreFiles$$ExternalSyntheticApiModelOutline0;
import com.google.common.math.LongMath;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.LongConsumer;
import java.util.function.Supplier;
import java.util.stream.BaseStream;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.CheckForNull;

@ElementTypesAreNonnullByDefault
/* loaded from: classes.dex */
public final class Streams {

    public interface DoubleFunctionWithIndex<R> {
        @ParametricNullness
        R apply(double d, long j);
    }

    public interface FunctionWithIndex<T, R> {
        @ParametricNullness
        R apply(@ParametricNullness T t, long j);
    }

    public interface IntFunctionWithIndex<R> {
        @ParametricNullness
        R apply(int i, long j);
    }

    public interface LongFunctionWithIndex<R> {
        @ParametricNullness
        R apply(long j, long j2);
    }

    static /* synthetic */ Spliterator lambda$concat$0(Spliterator spliterator) {
        return spliterator;
    }

    static /* synthetic */ Spliterator.OfInt lambda$concat$2(Spliterator.OfInt ofInt) {
        return ofInt;
    }

    static /* synthetic */ Spliterator.OfLong lambda$concat$4(Spliterator.OfLong ofLong) {
        return ofLong;
    }

    static /* synthetic */ Spliterator.OfDouble lambda$concat$6(Spliterator.OfDouble ofDouble) {
        return ofDouble;
    }

    public static <T> Stream<T> stream(Iterable<T> iterable) {
        Spliterator spliterator;
        Stream<T> stream;
        Stream<T> stream2;
        if (iterable instanceof Collection) {
            stream2 = ((Collection) iterable).stream();
            return stream2;
        }
        spliterator = iterable.spliterator();
        stream = StreamSupport.stream(spliterator, false);
        return stream;
    }

    @Deprecated
    public static <T> Stream<T> stream(Collection<T> collection) {
        Stream<T> stream;
        stream = collection.stream();
        return stream;
    }

    public static <T> Stream<T> stream(Iterator<T> it) {
        Spliterator spliteratorUnknownSize;
        Stream<T> stream;
        spliteratorUnknownSize = Spliterators.spliteratorUnknownSize(it, 0);
        stream = StreamSupport.stream(spliteratorUnknownSize, false);
        return stream;
    }

    public static <T> Stream<T> stream(Optional<T> optional) {
        Stream<T> empty;
        Stream<T> of;
        if (optional.isPresent()) {
            of = Stream.of(optional.get());
            return of;
        }
        empty = Stream.empty();
        return empty;
    }

    public static <T> Stream<T> stream(java.util.Optional<T> optional) {
        boolean isPresent;
        Stream<T> empty;
        Object obj;
        Stream<T> of;
        isPresent = optional.isPresent();
        if (!isPresent) {
            empty = Stream.empty();
            return empty;
        }
        obj = optional.get();
        of = Stream.of(obj);
        return of;
    }

    public static IntStream stream(OptionalInt optionalInt) {
        boolean isPresent;
        IntStream empty;
        int asInt;
        IntStream of;
        isPresent = optionalInt.isPresent();
        if (!isPresent) {
            empty = IntStream.empty();
            return empty;
        }
        asInt = optionalInt.getAsInt();
        of = IntStream.of(asInt);
        return of;
    }

    public static LongStream stream(OptionalLong optionalLong) {
        boolean isPresent;
        LongStream empty;
        long asLong;
        LongStream of;
        isPresent = optionalLong.isPresent();
        if (!isPresent) {
            empty = LongStream.empty();
            return empty;
        }
        asLong = optionalLong.getAsLong();
        of = LongStream.of(asLong);
        return of;
    }

    public static DoubleStream stream(OptionalDouble optionalDouble) {
        boolean isPresent;
        DoubleStream empty;
        double asDouble;
        DoubleStream of;
        isPresent = optionalDouble.isPresent();
        if (!isPresent) {
            empty = DoubleStream.empty();
            return empty;
        }
        asDouble = optionalDouble.getAsDouble();
        of = DoubleStream.of(asDouble);
        return of;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closeAll(BaseStream<?, ?>[] baseStreamArr) {
        for (BaseStream<?, ?> baseStream : baseStreamArr) {
            baseStream.close();
        }
    }

    @SafeVarargs
    public static <T> Stream<T> concat(final Stream<? extends T>... streamArr) {
        Stream stream;
        BaseStream onClose;
        boolean isParallel;
        Spliterator spliterator;
        int characteristics;
        long estimateSize;
        ImmutableList.Builder builder = new ImmutableList.Builder(streamArr.length);
        long j = 0;
        boolean z = false;
        int i = 336;
        for (Stream<? extends T> stream2 : streamArr) {
            isParallel = stream2.isParallel();
            z |= isParallel;
            spliterator = stream2.spliterator();
            builder.add((ImmutableList.Builder) spliterator);
            characteristics = spliterator.characteristics();
            i &= characteristics;
            estimateSize = spliterator.estimateSize();
            j = LongMath.saturatedAdd(j, estimateSize);
        }
        stream = StreamSupport.stream(CollectSpliterators.flatMap(builder.build().spliterator(), new Function() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda66
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Streams.lambda$concat$0((Spliterator) obj);
            }
        }, i, j), z);
        onClose = stream.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda67
            @Override // java.lang.Runnable
            public final void run() {
                Streams.closeAll(streamArr);
            }
        });
        return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose);
    }

    public static IntStream concat(final IntStream... intStreamArr) {
        IntStream intStream;
        BaseStream onClose;
        boolean isParallel;
        Spliterator.OfInt spliterator;
        int characteristics;
        long estimateSize;
        ImmutableList.Builder builder = new ImmutableList.Builder(intStreamArr.length);
        long j = 0;
        boolean z = false;
        int i = 336;
        for (IntStream intStream2 : intStreamArr) {
            isParallel = intStream2.isParallel();
            z |= isParallel;
            spliterator = intStream2.spliterator();
            builder.add((ImmutableList.Builder) spliterator);
            characteristics = spliterator.characteristics();
            i &= characteristics;
            estimateSize = spliterator.estimateSize();
            j = LongMath.saturatedAdd(j, estimateSize);
        }
        intStream = StreamSupport.intStream(CollectSpliterators.flatMapToInt(builder.build().spliterator(), new Function() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda70
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Streams.lambda$concat$2((Spliterator.OfInt) obj);
            }
        }, i, j), z);
        onClose = intStream.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda71
            @Override // java.lang.Runnable
            public final void run() {
                Streams.closeAll(intStreamArr);
            }
        });
        return Optional$$ExternalSyntheticApiModelOutline0.m320m((Object) onClose);
    }

    public static LongStream concat(final LongStream... longStreamArr) {
        LongStream longStream;
        BaseStream onClose;
        boolean isParallel;
        Spliterator.OfLong spliterator;
        int characteristics;
        long estimateSize;
        ImmutableList.Builder builder = new ImmutableList.Builder(longStreamArr.length);
        long j = 0;
        boolean z = false;
        int i = 336;
        for (LongStream longStream2 : longStreamArr) {
            isParallel = longStream2.isParallel();
            z |= isParallel;
            spliterator = longStream2.spliterator();
            builder.add((ImmutableList.Builder) spliterator);
            characteristics = spliterator.characteristics();
            i &= characteristics;
            estimateSize = spliterator.estimateSize();
            j = LongMath.saturatedAdd(j, estimateSize);
        }
        longStream = StreamSupport.longStream(CollectSpliterators.flatMapToLong(builder.build().spliterator(), new Function() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda63
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Streams.lambda$concat$4((Spliterator.OfLong) obj);
            }
        }, i, j), z);
        onClose = longStream.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda64
            @Override // java.lang.Runnable
            public final void run() {
                Streams.closeAll(longStreamArr);
            }
        });
        return Optional$$ExternalSyntheticApiModelOutline0.m321m((Object) onClose);
    }

    public static DoubleStream concat(final DoubleStream... doubleStreamArr) {
        DoubleStream doubleStream;
        BaseStream onClose;
        boolean isParallel;
        Spliterator.OfDouble spliterator;
        int characteristics;
        long estimateSize;
        ImmutableList.Builder builder = new ImmutableList.Builder(doubleStreamArr.length);
        long j = 0;
        boolean z = false;
        int i = 336;
        for (DoubleStream doubleStream2 : doubleStreamArr) {
            isParallel = doubleStream2.isParallel();
            z |= isParallel;
            spliterator = doubleStream2.spliterator();
            builder.add((ImmutableList.Builder) spliterator);
            characteristics = spliterator.characteristics();
            i &= characteristics;
            estimateSize = spliterator.estimateSize();
            j = LongMath.saturatedAdd(j, estimateSize);
        }
        doubleStream = StreamSupport.doubleStream(CollectSpliterators.flatMapToDouble(builder.build().spliterator(), new Function() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda61
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Streams.lambda$concat$6((Spliterator.OfDouble) obj);
            }
        }, i, j), z);
        onClose = doubleStream.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda62
            @Override // java.lang.Runnable
            public final void run() {
                Streams.closeAll(doubleStreamArr);
            }
        });
        return MoreFiles$$ExternalSyntheticApiModelOutline0.m380m((Object) onClose);
    }

    public static <A, B, R> Stream<R> zip(Stream<A> stream, Stream<B> stream2, final BiFunction<? super A, ? super B, R> biFunction) {
        boolean isParallel;
        boolean z;
        Spliterator spliterator;
        Spliterator spliterator2;
        int characteristics;
        int characteristics2;
        final Iterator it;
        final Iterator it2;
        long estimateSize;
        long estimateSize2;
        Stream stream3;
        BaseStream onClose;
        BaseStream onClose2;
        boolean isParallel2;
        Preconditions.checkNotNull(stream);
        Preconditions.checkNotNull(stream2);
        Preconditions.checkNotNull(biFunction);
        isParallel = stream.isParallel();
        if (!isParallel) {
            isParallel2 = stream2.isParallel();
            if (!isParallel2) {
                z = false;
                spliterator = stream.spliterator();
                spliterator2 = stream2.spliterator();
                characteristics = spliterator.characteristics();
                characteristics2 = spliterator2.characteristics();
                it = Spliterators.iterator(spliterator);
                it2 = Spliterators.iterator(spliterator2);
                estimateSize = spliterator.estimateSize();
                estimateSize2 = spliterator2.estimateSize();
                stream3 = StreamSupport.stream(new Spliterators.AbstractSpliterator<R>(Math.min(estimateSize, estimateSize2), characteristics & characteristics2 & 80) { // from class: com.google.common.collect.Streams.1
                    @Override // java.util.Spliterator
                    public boolean tryAdvance(Consumer<? super R> consumer) {
                        Object apply;
                        if (!it.hasNext() || !it2.hasNext()) {
                            return false;
                        }
                        apply = biFunction.apply(it.next(), it2.next());
                        consumer.accept(apply);
                        return true;
                    }
                }, z);
                Objects.requireNonNull(stream);
                onClose = stream3.onClose(new Streams$$ExternalSyntheticLambda65(stream));
                Stream m323m = Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose);
                Objects.requireNonNull(stream2);
                onClose2 = m323m.onClose(new Streams$$ExternalSyntheticLambda65(stream2));
                return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose2);
            }
        }
        z = true;
        spliterator = stream.spliterator();
        spliterator2 = stream2.spliterator();
        characteristics = spliterator.characteristics();
        characteristics2 = spliterator2.characteristics();
        it = Spliterators.iterator(spliterator);
        it2 = Spliterators.iterator(spliterator2);
        estimateSize = spliterator.estimateSize();
        estimateSize2 = spliterator2.estimateSize();
        stream3 = StreamSupport.stream(new Spliterators.AbstractSpliterator<R>(Math.min(estimateSize, estimateSize2), characteristics & characteristics2 & 80) { // from class: com.google.common.collect.Streams.1
            @Override // java.util.Spliterator
            public boolean tryAdvance(Consumer<? super R> consumer) {
                Object apply;
                if (!it.hasNext() || !it2.hasNext()) {
                    return false;
                }
                apply = biFunction.apply(it.next(), it2.next());
                consumer.accept(apply);
                return true;
            }
        }, z);
        Objects.requireNonNull(stream);
        onClose = stream3.onClose(new Streams$$ExternalSyntheticLambda65(stream));
        Stream m323m2 = Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose);
        Objects.requireNonNull(stream2);
        onClose2 = m323m2.onClose(new Streams$$ExternalSyntheticLambda65(stream2));
        return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose2);
    }

    public static <A, B> void forEachPair(Stream<A> stream, Stream<B> stream2, final BiConsumer<? super A, ? super B> biConsumer) {
        boolean isParallel;
        boolean isParallel2;
        Iterator it;
        Iterator it2;
        Preconditions.checkNotNull(biConsumer);
        isParallel = stream.isParallel();
        if (!isParallel) {
            isParallel2 = stream2.isParallel();
            if (!isParallel2) {
                it = stream.iterator();
                it2 = stream2.iterator();
                while (it.hasNext() && it2.hasNext()) {
                    biConsumer.accept(it.next(), it2.next());
                }
                return;
            }
        }
        zip(stream, stream2, new BiFunction() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda72
            @Override // java.util.function.BiFunction
            public final Object apply(Object obj, Object obj2) {
                return new Streams.TemporaryPair(obj, obj2);
            }
        }).forEach(new Consumer() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda73
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                biConsumer.accept(r2.a, ((Streams.TemporaryPair) obj).b);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    static class TemporaryPair<A, B> {

        @ParametricNullness
        final A a;

        @ParametricNullness
        final B b;

        TemporaryPair(@ParametricNullness A a, @ParametricNullness B b) {
            this.a = a;
            this.b = b;
        }
    }

    public static <T, R> Stream<R> mapWithIndex(Stream<T> stream, final FunctionWithIndex<? super T, ? extends R> functionWithIndex) {
        boolean isParallel;
        Spliterator spliterator;
        boolean hasCharacteristics;
        Stream stream2;
        BaseStream onClose;
        final Iterator it;
        long estimateSize;
        int characteristics;
        Stream stream3;
        BaseStream onClose2;
        Preconditions.checkNotNull(stream);
        Preconditions.checkNotNull(functionWithIndex);
        isParallel = stream.isParallel();
        spliterator = stream.spliterator();
        hasCharacteristics = spliterator.hasCharacteristics(16384);
        if (!hasCharacteristics) {
            it = Spliterators.iterator(spliterator);
            estimateSize = spliterator.estimateSize();
            characteristics = spliterator.characteristics();
            stream3 = StreamSupport.stream(new Spliterators.AbstractSpliterator<R>(estimateSize, characteristics & 80) { // from class: com.google.common.collect.Streams.2
                long index = 0;

                @Override // java.util.Spliterator
                public boolean tryAdvance(Consumer<? super R> consumer) {
                    if (!it.hasNext()) {
                        return false;
                    }
                    FunctionWithIndex functionWithIndex2 = functionWithIndex;
                    Object next = it.next();
                    long j = this.index;
                    this.index = 1 + j;
                    consumer.accept(functionWithIndex2.apply(next, j));
                    return true;
                }
            }, isParallel);
            Objects.requireNonNull(stream);
            onClose2 = stream3.onClose(new Streams$$ExternalSyntheticLambda65(stream));
            return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose2);
        }
        stream2 = StreamSupport.stream(new C1Splitr(spliterator, 0L, functionWithIndex), isParallel);
        Objects.requireNonNull(stream);
        onClose = stream2.onClose(new Streams$$ExternalSyntheticLambda65(stream));
        return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose);
    }

    /* JADX INFO: Add missing generic type declarations: [R, T] */
    /* renamed from: com.google.common.collect.Streams$1Splitr, reason: invalid class name */
    class C1Splitr<R, T> extends MapWithIndexSpliterator<Spliterator<T>, R, C1Splitr> implements Consumer<T> {

        @CheckForNull
        T holder;
        final /* synthetic */ FunctionWithIndex val$function;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Not initialized variable reg: 4, insn: 0x0000: IPUT (r4 I:com.google.common.collect.Streams$FunctionWithIndex), (r0 I:com.google.common.collect.Streams$1Splitr) (LINE:458) com.google.common.collect.Streams.1Splitr.val$function com.google.common.collect.Streams$FunctionWithIndex, block:B:1:0x0000 */
        C1Splitr(Spliterator spliterator, Spliterator<T> spliterator2, long j) {
            super(spliterator, spliterator2);
            FunctionWithIndex functionWithIndex;
            this.val$function = functionWithIndex;
        }

        @Override // java.util.function.Consumer
        public void accept(@ParametricNullness T t) {
            this.holder = t;
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.Spliterator
        public boolean tryAdvance(Consumer<? super R> consumer) {
            boolean tryAdvance;
            tryAdvance = this.fromSpliterator.tryAdvance(this);
            if (!tryAdvance) {
                return false;
            }
            try {
                FunctionWithIndex functionWithIndex = this.val$function;
                Object uncheckedCastNullableTToT = NullnessCasts.uncheckedCastNullableTToT(this.holder);
                long j = this.index;
                this.index = 1 + j;
                consumer.accept(functionWithIndex.apply(uncheckedCastNullableTToT, j));
                this.holder = null;
                return true;
            } catch (Throwable th) {
                this.holder = null;
                throw th;
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.google.common.collect.Streams.MapWithIndexSpliterator
        public C1Splitr createSplit(Spliterator<T> spliterator, long j) {
            return new C1Splitr(spliterator, j, this.val$function);
        }
    }

    public static <R> Stream<R> mapWithIndex(final IntStream intStream, final IntFunctionWithIndex<R> intFunctionWithIndex) {
        boolean isParallel;
        Spliterator.OfInt spliterator;
        boolean hasCharacteristics;
        Stream stream;
        BaseStream onClose;
        final PrimitiveIterator.OfInt it;
        long estimateSize;
        int characteristics;
        Stream stream2;
        BaseStream onClose2;
        Preconditions.checkNotNull(intStream);
        Preconditions.checkNotNull(intFunctionWithIndex);
        isParallel = intStream.isParallel();
        spliterator = intStream.spliterator();
        hasCharacteristics = spliterator.hasCharacteristics(16384);
        if (!hasCharacteristics) {
            it = Spliterators.iterator(spliterator);
            estimateSize = spliterator.estimateSize();
            characteristics = spliterator.characteristics();
            stream2 = StreamSupport.stream(new Spliterators.AbstractSpliterator<R>(estimateSize, characteristics & 80) { // from class: com.google.common.collect.Streams.3
                long index = 0;

                @Override // java.util.Spliterator
                public boolean tryAdvance(Consumer<? super R> consumer) {
                    boolean hasNext;
                    int nextInt;
                    hasNext = it.hasNext();
                    if (!hasNext) {
                        return false;
                    }
                    IntFunctionWithIndex intFunctionWithIndex2 = intFunctionWithIndex;
                    nextInt = it.nextInt();
                    long j = this.index;
                    this.index = 1 + j;
                    consumer.accept(intFunctionWithIndex2.apply(nextInt, j));
                    return true;
                }
            }, isParallel);
            Objects.requireNonNull(intStream);
            onClose2 = stream2.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda75
                @Override // java.lang.Runnable
                public final void run() {
                    intStream.close();
                }
            });
            return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose2);
        }
        stream = StreamSupport.stream(new C2Splitr(spliterator, 0L, intFunctionWithIndex), isParallel);
        Objects.requireNonNull(intStream);
        onClose = stream.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda75
            @Override // java.lang.Runnable
            public final void run() {
                intStream.close();
            }
        });
        return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose);
    }

    /* JADX INFO: Add missing generic type declarations: [R] */
    /* renamed from: com.google.common.collect.Streams$2Splitr, reason: invalid class name */
    class C2Splitr<R> extends MapWithIndexSpliterator<Spliterator.OfInt, R, C2Splitr> implements IntConsumer, Spliterator<R> {
        int holder;
        final /* synthetic */ IntFunctionWithIndex val$function;

        @Override // com.google.common.collect.Streams.MapWithIndexSpliterator
        /* bridge */ /* synthetic */ C2Splitr createSplit(Spliterator.OfInt ofInt, long j) {
            return createSplit2(Optional$$ExternalSyntheticApiModelOutline0.m306m((Object) ofInt), j);
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Not initialized variable reg: 4, insn: 0x0000: IPUT (r4 I:com.google.common.collect.Streams$IntFunctionWithIndex), (r0 I:com.google.common.collect.Streams$2Splitr) (LINE:542) com.google.common.collect.Streams.2Splitr.val$function com.google.common.collect.Streams$IntFunctionWithIndex, block:B:1:0x0000 */
        C2Splitr(Spliterator.OfInt ofInt, Spliterator.OfInt ofInt2, long j) {
            super(ofInt, ofInt2);
            IntFunctionWithIndex intFunctionWithIndex;
            this.val$function = intFunctionWithIndex;
        }

        @Override // java.util.function.IntConsumer
        public void accept(int i) {
            this.holder = i;
        }

        @Override // java.util.Spliterator
        public boolean tryAdvance(Consumer<? super R> consumer) {
            boolean tryAdvance;
            tryAdvance = Optional$$ExternalSyntheticApiModelOutline0.m306m((Object) this.fromSpliterator).tryAdvance((IntConsumer) this);
            if (!tryAdvance) {
                return false;
            }
            IntFunctionWithIndex intFunctionWithIndex = this.val$function;
            int i = this.holder;
            long j = this.index;
            this.index = 1 + j;
            consumer.accept(intFunctionWithIndex.apply(i, j));
            return true;
        }

        /* renamed from: createSplit, reason: avoid collision after fix types in other method */
        C2Splitr createSplit2(Spliterator.OfInt ofInt, long j) {
            return new C2Splitr(ofInt, j, this.val$function);
        }
    }

    public static <R> Stream<R> mapWithIndex(final LongStream longStream, final LongFunctionWithIndex<R> longFunctionWithIndex) {
        boolean isParallel;
        Spliterator.OfLong spliterator;
        boolean hasCharacteristics;
        Stream stream;
        BaseStream onClose;
        final PrimitiveIterator.OfLong it;
        long estimateSize;
        int characteristics;
        Stream stream2;
        BaseStream onClose2;
        Preconditions.checkNotNull(longStream);
        Preconditions.checkNotNull(longFunctionWithIndex);
        isParallel = longStream.isParallel();
        spliterator = longStream.spliterator();
        hasCharacteristics = spliterator.hasCharacteristics(16384);
        if (!hasCharacteristics) {
            it = Spliterators.iterator(spliterator);
            estimateSize = spliterator.estimateSize();
            characteristics = spliterator.characteristics();
            stream2 = StreamSupport.stream(new Spliterators.AbstractSpliterator<R>(estimateSize, characteristics & 80) { // from class: com.google.common.collect.Streams.4
                long index = 0;

                @Override // java.util.Spliterator
                public boolean tryAdvance(Consumer<? super R> consumer) {
                    boolean hasNext;
                    long nextLong;
                    hasNext = it.hasNext();
                    if (!hasNext) {
                        return false;
                    }
                    LongFunctionWithIndex longFunctionWithIndex2 = longFunctionWithIndex;
                    nextLong = it.nextLong();
                    long j = this.index;
                    this.index = 1 + j;
                    consumer.accept(longFunctionWithIndex2.apply(nextLong, j));
                    return true;
                }
            }, isParallel);
            Objects.requireNonNull(longStream);
            onClose2 = stream2.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda58
                @Override // java.lang.Runnable
                public final void run() {
                    longStream.close();
                }
            });
            return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose2);
        }
        stream = StreamSupport.stream(new C3Splitr(spliterator, 0L, longFunctionWithIndex), isParallel);
        Objects.requireNonNull(longStream);
        onClose = stream.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda58
            @Override // java.lang.Runnable
            public final void run() {
                longStream.close();
            }
        });
        return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose);
    }

    /* JADX INFO: Add missing generic type declarations: [R] */
    /* renamed from: com.google.common.collect.Streams$3Splitr, reason: invalid class name */
    class C3Splitr<R> extends MapWithIndexSpliterator<Spliterator.OfLong, R, C3Splitr> implements LongConsumer, Spliterator<R> {
        long holder;
        final /* synthetic */ LongFunctionWithIndex val$function;

        @Override // com.google.common.collect.Streams.MapWithIndexSpliterator
        /* bridge */ /* synthetic */ C3Splitr createSplit(Spliterator.OfLong ofLong, long j) {
            return createSplit2(Optional$$ExternalSyntheticApiModelOutline0.m308m((Object) ofLong), j);
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Not initialized variable reg: 4, insn: 0x0000: IPUT (r4 I:com.google.common.collect.Streams$LongFunctionWithIndex), (r0 I:com.google.common.collect.Streams$3Splitr) (LINE:621) com.google.common.collect.Streams.3Splitr.val$function com.google.common.collect.Streams$LongFunctionWithIndex, block:B:1:0x0000 */
        C3Splitr(Spliterator.OfLong ofLong, Spliterator.OfLong ofLong2, long j) {
            super(ofLong, ofLong2);
            LongFunctionWithIndex longFunctionWithIndex;
            this.val$function = longFunctionWithIndex;
        }

        @Override // java.util.function.LongConsumer
        public void accept(long j) {
            this.holder = j;
        }

        @Override // java.util.Spliterator
        public boolean tryAdvance(Consumer<? super R> consumer) {
            boolean tryAdvance;
            tryAdvance = Optional$$ExternalSyntheticApiModelOutline0.m308m((Object) this.fromSpliterator).tryAdvance((LongConsumer) this);
            if (!tryAdvance) {
                return false;
            }
            LongFunctionWithIndex longFunctionWithIndex = this.val$function;
            long j = this.holder;
            long j2 = this.index;
            this.index = 1 + j2;
            consumer.accept(longFunctionWithIndex.apply(j, j2));
            return true;
        }

        /* renamed from: createSplit, reason: avoid collision after fix types in other method */
        C3Splitr createSplit2(Spliterator.OfLong ofLong, long j) {
            return new C3Splitr(ofLong, j, this.val$function);
        }
    }

    public static <R> Stream<R> mapWithIndex(final DoubleStream doubleStream, final DoubleFunctionWithIndex<R> doubleFunctionWithIndex) {
        boolean isParallel;
        Spliterator.OfDouble spliterator;
        boolean hasCharacteristics;
        Stream stream;
        BaseStream onClose;
        final PrimitiveIterator.OfDouble it;
        long estimateSize;
        int characteristics;
        Stream stream2;
        BaseStream onClose2;
        Preconditions.checkNotNull(doubleStream);
        Preconditions.checkNotNull(doubleFunctionWithIndex);
        isParallel = doubleStream.isParallel();
        spliterator = doubleStream.spliterator();
        hasCharacteristics = spliterator.hasCharacteristics(16384);
        if (!hasCharacteristics) {
            it = Spliterators.iterator(spliterator);
            estimateSize = spliterator.estimateSize();
            characteristics = spliterator.characteristics();
            stream2 = StreamSupport.stream(new Spliterators.AbstractSpliterator<R>(estimateSize, characteristics & 80) { // from class: com.google.common.collect.Streams.5
                long index = 0;

                @Override // java.util.Spliterator
                public boolean tryAdvance(Consumer<? super R> consumer) {
                    boolean hasNext;
                    double nextDouble;
                    hasNext = it.hasNext();
                    if (!hasNext) {
                        return false;
                    }
                    DoubleFunctionWithIndex doubleFunctionWithIndex2 = doubleFunctionWithIndex;
                    nextDouble = it.nextDouble();
                    long j = this.index;
                    this.index = 1 + j;
                    consumer.accept(doubleFunctionWithIndex2.apply(nextDouble, j));
                    return true;
                }
            }, isParallel);
            Objects.requireNonNull(doubleStream);
            onClose2 = stream2.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda57
                @Override // java.lang.Runnable
                public final void run() {
                    doubleStream.close();
                }
            });
            return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose2);
        }
        stream = StreamSupport.stream(new C4Splitr(spliterator, 0L, doubleFunctionWithIndex), isParallel);
        Objects.requireNonNull(doubleStream);
        onClose = stream.onClose(new Runnable() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda57
            @Override // java.lang.Runnable
            public final void run() {
                doubleStream.close();
            }
        });
        return Optional$$ExternalSyntheticApiModelOutline0.m323m((Object) onClose);
    }

    /* JADX INFO: Add missing generic type declarations: [R] */
    /* renamed from: com.google.common.collect.Streams$4Splitr, reason: invalid class name */
    class C4Splitr<R> extends MapWithIndexSpliterator<Spliterator.OfDouble, R, C4Splitr> implements DoubleConsumer, Spliterator<R> {
        double holder;
        final /* synthetic */ DoubleFunctionWithIndex val$function;

        @Override // com.google.common.collect.Streams.MapWithIndexSpliterator
        /* bridge */ /* synthetic */ C4Splitr createSplit(Spliterator.OfDouble ofDouble, long j) {
            return createSplit2(Optional$$ExternalSyntheticApiModelOutline0.m305m((Object) ofDouble), j);
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Not initialized variable reg: 4, insn: 0x0000: IPUT (r4 I:com.google.common.collect.Streams$DoubleFunctionWithIndex), (r0 I:com.google.common.collect.Streams$4Splitr) (LINE:700) com.google.common.collect.Streams.4Splitr.val$function com.google.common.collect.Streams$DoubleFunctionWithIndex, block:B:1:0x0000 */
        C4Splitr(Spliterator.OfDouble ofDouble, Spliterator.OfDouble ofDouble2, long j) {
            super(ofDouble, ofDouble2);
            DoubleFunctionWithIndex doubleFunctionWithIndex;
            this.val$function = doubleFunctionWithIndex;
        }

        @Override // java.util.function.DoubleConsumer
        public void accept(double d) {
            this.holder = d;
        }

        @Override // java.util.Spliterator
        public boolean tryAdvance(Consumer<? super R> consumer) {
            boolean tryAdvance;
            tryAdvance = Optional$$ExternalSyntheticApiModelOutline0.m305m((Object) this.fromSpliterator).tryAdvance((DoubleConsumer) this);
            if (!tryAdvance) {
                return false;
            }
            DoubleFunctionWithIndex doubleFunctionWithIndex = this.val$function;
            double d = this.holder;
            long j = this.index;
            this.index = 1 + j;
            consumer.accept(doubleFunctionWithIndex.apply(d, j));
            return true;
        }

        /* renamed from: createSplit, reason: avoid collision after fix types in other method */
        C4Splitr createSplit2(Spliterator.OfDouble ofDouble, long j) {
            return new C4Splitr(ofDouble, j, this.val$function);
        }
    }

    private static abstract class MapWithIndexSpliterator<F extends Spliterator<?>, R, S extends MapWithIndexSpliterator<F, R, S>> implements Spliterator<R> {
        final F fromSpliterator;
        long index;

        abstract S createSplit(F f, long j);

        MapWithIndexSpliterator(F f, long j) {
            this.fromSpliterator = f;
            this.index = j;
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.util.Spliterator
        @CheckForNull
        public S trySplit() {
            Spliterator trySplit;
            long exactSizeIfKnown;
            trySplit = this.fromSpliterator.trySplit();
            if (trySplit == null) {
                return null;
            }
            S s = (S) createSplit(trySplit, this.index);
            long j = this.index;
            exactSizeIfKnown = trySplit.getExactSizeIfKnown();
            this.index = j + exactSizeIfKnown;
            return s;
        }

        @Override // java.util.Spliterator
        public long estimateSize() {
            long estimateSize;
            estimateSize = this.fromSpliterator.estimateSize();
            return estimateSize;
        }

        @Override // java.util.Spliterator
        public int characteristics() {
            int characteristics;
            characteristics = this.fromSpliterator.characteristics();
            return characteristics & 16464;
        }
    }

    /* renamed from: com.google.common.collect.Streams$1OptionalState, reason: invalid class name */
    class C1OptionalState {
        boolean set = false;

        @CheckForNull
        T value = null;

        C1OptionalState() {
        }

        void set(T t) {
            this.set = true;
            this.value = t;
        }

        /* JADX WARN: Type inference failed for: r0v1, types: [T, java.lang.Object] */
        T get() {
            return Objects.requireNonNull(this.value);
        }
    }

    public static <T> java.util.Optional<T> findLast(Stream<T> stream) {
        Spliterator spliterator;
        java.util.Optional<T> empty;
        long exactSizeIfKnown;
        boolean hasCharacteristics;
        Spliterator trySplit;
        java.util.Optional<T> of;
        long exactSizeIfKnown2;
        long exactSizeIfKnown3;
        Spliterator trySplit2;
        java.util.Optional<T> of2;
        long exactSizeIfKnown4;
        final C1OptionalState c1OptionalState = new C1OptionalState();
        ArrayDeque arrayDeque = new ArrayDeque();
        spliterator = stream.spliterator();
        arrayDeque.addLast(spliterator);
        while (!arrayDeque.isEmpty()) {
            Spliterator m311m = Optional$$ExternalSyntheticApiModelOutline0.m311m(arrayDeque.removeLast());
            exactSizeIfKnown = m311m.getExactSizeIfKnown();
            if (exactSizeIfKnown != 0) {
                hasCharacteristics = m311m.hasCharacteristics(16384);
                if (hasCharacteristics) {
                    while (true) {
                        trySplit = m311m.trySplit();
                        if (trySplit == null) {
                            break;
                        }
                        exactSizeIfKnown2 = trySplit.getExactSizeIfKnown();
                        if (exactSizeIfKnown2 == 0) {
                            break;
                        }
                        exactSizeIfKnown3 = m311m.getExactSizeIfKnown();
                        if (exactSizeIfKnown3 == 0) {
                            m311m = trySplit;
                            break;
                        }
                    }
                    m311m.forEachRemaining(new Consumer() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda74
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            Streams.C1OptionalState.this.set(obj);
                        }
                    });
                    of = java.util.Optional.of(c1OptionalState.get());
                    return of;
                }
                trySplit2 = m311m.trySplit();
                if (trySplit2 != null) {
                    exactSizeIfKnown4 = trySplit2.getExactSizeIfKnown();
                    if (exactSizeIfKnown4 != 0) {
                        arrayDeque.addLast(trySplit2);
                        arrayDeque.addLast(m311m);
                    }
                }
                m311m.forEachRemaining(new Consumer() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda74
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        Streams.C1OptionalState.this.set(obj);
                    }
                });
                if (c1OptionalState.set) {
                    of2 = java.util.Optional.of(c1OptionalState.get());
                    return of2;
                }
            }
        }
        empty = java.util.Optional.empty();
        return empty;
    }

    public static OptionalInt findLast(IntStream intStream) {
        Stream boxed;
        java.util.Optional map;
        Object orElseGet;
        boxed = intStream.boxed();
        map = findLast(boxed).map(new Function() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda59
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                OptionalInt of;
                of = OptionalInt.of(((Integer) obj).intValue());
                return of;
            }
        });
        orElseGet = map.orElseGet(new Supplier() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda60
            @Override // java.util.function.Supplier
            public final Object get() {
                OptionalInt empty;
                empty = OptionalInt.empty();
                return empty;
            }
        });
        return Optional$$ExternalSyntheticApiModelOutline0.m303m(orElseGet);
    }

    public static OptionalLong findLast(LongStream longStream) {
        Stream boxed;
        java.util.Optional map;
        Object orElseGet;
        boxed = longStream.boxed();
        map = findLast(boxed).map(new Function() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda68
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                OptionalLong of;
                of = OptionalLong.of(((Long) obj).longValue());
                return of;
            }
        });
        orElseGet = map.orElseGet(new Supplier() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda69
            @Override // java.util.function.Supplier
            public final Object get() {
                OptionalLong empty;
                empty = OptionalLong.empty();
                return empty;
            }
        });
        return URL$$ExternalSyntheticApiModelOutline0.m234m(orElseGet);
    }

    public static OptionalDouble findLast(DoubleStream doubleStream) {
        Stream boxed;
        java.util.Optional map;
        Object orElseGet;
        boxed = doubleStream.boxed();
        map = findLast(boxed).map(new Function() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda55
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                OptionalDouble of;
                of = OptionalDouble.of(((Double) obj).doubleValue());
                return of;
            }
        });
        orElseGet = map.orElseGet(new Supplier() { // from class: com.google.common.collect.Streams$$ExternalSyntheticLambda56
            @Override // java.util.function.Supplier
            public final Object get() {
                OptionalDouble empty;
                empty = OptionalDouble.empty();
                return empty;
            }
        });
        return URL$$ExternalSyntheticApiModelOutline0.m233m(orElseGet);
    }

    private Streams() {
    }
}
