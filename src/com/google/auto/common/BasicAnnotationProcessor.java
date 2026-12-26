package com.google.auto.common;

import com.google.auto.common.BasicAnnotationProcessor;
import com.google.common.base.Ascii;
import com.google.common.base.Function;
import com.google.common.base.Optional;
import com.google.common.base.Preconditions;
import com.google.common.base.Predicates;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSetMultimap;
import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import com.google.common.collect.SetMultimap;
import com.google.common.collect.Sets;
import com.google.common.collect.UnmodifiableIterator;
import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Name;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;
import javax.lang.model.util.SimpleElementVisitor8;
import javax.tools.Diagnostic;
import kotlin.UByte$$ExternalSyntheticBackport0;

/* loaded from: classes.dex */
public abstract class BasicAnnotationProcessor extends AbstractProcessor {
    private Elements elements;
    private Messager messager;
    private ImmutableList<? extends Step> steps;
    private final Set<ElementName> deferredElementNames = new LinkedHashSet();
    private final SetMultimap<Step, ElementName> elementsDeferredBySteps = LinkedHashMultimap.create();

    @Deprecated
    public interface ProcessingStep {
        Set<? extends Class<? extends Annotation>> annotations();

        Set<? extends Element> process(SetMultimap<Class<? extends Annotation>, Element> setMultimap);
    }

    public interface Step {
        Set<String> annotations();

        Set<? extends Element> process(ImmutableSetMultimap<String, Element> immutableSetMultimap);
    }

    @Deprecated
    protected void postProcess() {
    }

    public final synchronized void init(ProcessingEnvironment processingEnvironment) {
        super.init(processingEnvironment);
        this.elements = processingEnvironment.getElementUtils();
        this.messager = processingEnvironment.getMessager();
        this.steps = ImmutableList.copyOf(steps());
    }

    @Deprecated
    protected Iterable<? extends ProcessingStep> initSteps() {
        throw new AssertionError("If steps() is not implemented, initSteps() must be.");
    }

    protected Iterable<? extends Step> steps() {
        return Iterables.transform(initSteps(), new Function() { // from class: com.google.auto.common.BasicAnnotationProcessor$$ExternalSyntheticLambda6
            @Override // com.google.common.base.Function, java.util.function.Function
            public final Object apply(Object obj) {
                return BasicAnnotationProcessor.asStep((BasicAnnotationProcessor.ProcessingStep) obj);
            }
        });
    }

    protected void postRound(RoundEnvironment roundEnvironment) {
        if (roundEnvironment.processingOver()) {
            return;
        }
        postProcess();
    }

    private ImmutableSet<TypeElement> getSupportedAnnotationTypeElements() {
        Stream flatMap;
        Object collect;
        Preconditions.checkState(this.steps != null);
        flatMap = this.steps.stream().flatMap(new java.util.function.Function() { // from class: com.google.auto.common.BasicAnnotationProcessor$$ExternalSyntheticLambda7
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return BasicAnnotationProcessor.this.m292xc20f175e((BasicAnnotationProcessor.Step) obj);
            }
        });
        collect = flatMap.collect(MoreStreams.toImmutableSet());
        return (ImmutableSet) collect;
    }

    /* renamed from: lambda$getSupportedAnnotationTypeElements$0$com-google-auto-common-BasicAnnotationProcessor, reason: not valid java name */
    /* synthetic */ Stream m292xc20f175e(Step step) {
        return getSupportedAnnotationTypeElements(step).stream();
    }

    private ImmutableSet<TypeElement> getSupportedAnnotationTypeElements(Step step) {
        Stream stream;
        Stream map;
        Stream filter;
        Object collect;
        stream = step.annotations().stream();
        final Elements elements = this.elements;
        elements.getClass();
        map = stream.map(new java.util.function.Function() { // from class: com.google.auto.common.BasicAnnotationProcessor$$ExternalSyntheticLambda12
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return elements.getTypeElement((String) obj);
            }
        });
        filter = map.filter(new Predicate() { // from class: com.google.auto.common.BasicAnnotationProcessor$$ExternalSyntheticLambda5
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return UByte$$ExternalSyntheticBackport0.m$1((TypeElement) obj);
            }
        });
        collect = filter.collect(MoreStreams.toImmutableSet());
        return (ImmutableSet) collect;
    }

    /* renamed from: getSupportedAnnotationTypes, reason: merged with bridge method [inline-methods] */
    public final ImmutableSet<String> m293getSupportedAnnotationTypes() {
        Stream flatMap;
        Object collect;
        Preconditions.checkState(this.steps != null);
        flatMap = this.steps.stream().flatMap(new java.util.function.Function() { // from class: com.google.auto.common.BasicAnnotationProcessor$$ExternalSyntheticLambda8
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return BasicAnnotationProcessor.lambda$getSupportedAnnotationTypes$1((BasicAnnotationProcessor.Step) obj);
            }
        });
        collect = flatMap.collect(MoreStreams.toImmutableSet());
        return (ImmutableSet) collect;
    }

    static /* synthetic */ Stream lambda$getSupportedAnnotationTypes$1(Step step) {
        Stream stream;
        stream = step.annotations().stream();
        return stream;
    }

    public final boolean process(Set<? extends TypeElement> set, RoundEnvironment roundEnvironment) {
        Preconditions.checkState(this.elements != null);
        Preconditions.checkState(this.messager != null);
        Preconditions.checkState(this.steps != null);
        if (roundEnvironment.processingOver()) {
            postRound(roundEnvironment);
            if (!roundEnvironment.errorRaised()) {
                reportMissingElements(ImmutableSet.builder().addAll((Iterable) this.deferredElementNames).addAll((Iterable) this.elementsDeferredBySteps.values()).build());
            }
            return false;
        }
        process(validElements(roundEnvironment));
        postRound(roundEnvironment);
        return false;
    }

    private void process(ImmutableSetMultimap<TypeElement, Element> immutableSetMultimap) {
        UnmodifiableIterator<? extends Step> it = this.steps.iterator();
        while (it.hasNext()) {
            Step next = it.next();
            ImmutableSet<TypeElement> supportedAnnotationTypeElements = getSupportedAnnotationTypeElements(next);
            ImmutableSetMultimap build = new ImmutableSetMultimap.Builder().putAll((Multimap) indexByAnnotation(this.elementsDeferredBySteps.get((SetMultimap<Step, ElementName>) next), supportedAnnotationTypeElements)).putAll((Multimap) Multimaps.filterKeys((SetMultimap) immutableSetMultimap, Predicates.in(supportedAnnotationTypeElements))).build();
            if (build.isEmpty()) {
                this.elementsDeferredBySteps.removeAll((Object) next);
            } else {
                this.elementsDeferredBySteps.replaceValues((SetMultimap<Step, ElementName>) next, Iterables.transform(next.process(toClassNameKeyedMultimap(build)), new Function() { // from class: com.google.auto.common.BasicAnnotationProcessor$$ExternalSyntheticLambda10
                    @Override // com.google.common.base.Function, java.util.function.Function
                    public final Object apply(Object obj) {
                        return BasicAnnotationProcessor.ElementName.forAnnotatedElement((Element) obj);
                    }
                }));
            }
        }
    }

    private void reportMissingElements(Set<ElementName> set) {
        for (ElementName elementName : set) {
            Optional<? extends Element> element = elementName.getElement(this.elements);
            if (element.isPresent()) {
                this.messager.printMessage(Diagnostic.Kind.ERROR, processingErrorMessage("this " + Ascii.toLowerCase(element.get().getKind().name())), element.get());
            } else {
                this.messager.printMessage(Diagnostic.Kind.ERROR, processingErrorMessage(elementName.name()));
            }
        }
    }

    private String processingErrorMessage(String str) {
        return String.format("[%s:MiscError] %s was unable to process %s because not all of its dependencies could be resolved. Check for compilation errors or a circular dependency with generated code.", getClass().getSimpleName(), getClass().getCanonicalName(), str);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private ImmutableSetMultimap<TypeElement, Element> validElements(RoundEnvironment roundEnvironment) {
        ImmutableSet copyOf = ImmutableSet.copyOf((Collection) this.deferredElementNames);
        this.deferredElementNames.clear();
        ImmutableSetMultimap.Builder builder = ImmutableSetMultimap.builder();
        UnmodifiableIterator it = copyOf.iterator();
        while (it.hasNext()) {
            ElementName elementName = (ElementName) it.next();
            Optional<? extends Element> element = elementName.getElement(this.elements);
            if (element.isPresent()) {
                findAnnotatedElements(element.get(), getSupportedAnnotationTypeElements(), builder);
            } else {
                this.deferredElementNames.add(elementName);
            }
        }
        ImmutableSetMultimap build = builder.build();
        ImmutableSetMultimap.Builder builder2 = ImmutableSetMultimap.builder();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        UnmodifiableIterator<TypeElement> it2 = getSupportedAnnotationTypeElements().iterator();
        while (it2.hasNext()) {
            TypeElement next = it2.next();
            UnmodifiableIterator it3 = Sets.union(roundEnvironment.getElementsAnnotatedWith(next), build.get((ImmutableSetMultimap) next)).iterator();
            while (it3.hasNext()) {
                Element element2 = (Element) it3.next();
                ElementName forAnnotatedElement = ElementName.forAnnotatedElement(element2);
                if (!linkedHashSet.contains(forAnnotatedElement)) {
                    if (!this.deferredElementNames.contains(forAnnotatedElement)) {
                        if (SuperficialValidation.validateElement(element2.getKind().equals(ElementKind.PACKAGE) ? element2 : getEnclosingType(element2))) {
                        }
                    }
                    this.deferredElementNames.add(forAnnotatedElement);
                }
                builder2.put((ImmutableSetMultimap.Builder) next, (TypeElement) element2);
                linkedHashSet.add(forAnnotatedElement);
            }
        }
        return builder2.build();
    }

    private ImmutableSetMultimap<TypeElement, Element> indexByAnnotation(Set<ElementName> set, ImmutableSet<TypeElement> immutableSet) {
        ImmutableSetMultimap.Builder builder = ImmutableSetMultimap.builder();
        Iterator<ElementName> it = set.iterator();
        while (it.hasNext()) {
            Optional<? extends Element> element = it.next().getElement(this.elements);
            if (element.isPresent()) {
                findAnnotatedElements(element.get(), immutableSet, builder);
            }
        }
        return builder.build();
    }

    private static void findAnnotatedElements(Element element, ImmutableSet<TypeElement> immutableSet, ImmutableSetMultimap.Builder<TypeElement, Element> builder) {
        for (Element element2 : element.getEnclosedElements()) {
            if (!element2.getKind().isClass() && !element2.getKind().isInterface()) {
                findAnnotatedElements(element2, immutableSet, builder);
            }
        }
        if (element instanceof ExecutableElement) {
            Iterator it = MoreElements.asExecutable(element).getParameters().iterator();
            while (it.hasNext()) {
                findAnnotatedElements((Element) it.next(), immutableSet, builder);
            }
        }
        UnmodifiableIterator<TypeElement> it2 = immutableSet.iterator();
        while (it2.hasNext()) {
            TypeElement next = it2.next();
            if (isAnnotationPresent(element, next)) {
                builder.put((ImmutableSetMultimap.Builder<TypeElement, Element>) next, (TypeElement) element);
            }
        }
    }

    private static boolean isAnnotationPresent(Element element, final TypeElement typeElement) {
        Stream stream;
        boolean anyMatch;
        stream = element.getAnnotationMirrors().stream();
        anyMatch = stream.anyMatch(new Predicate() { // from class: com.google.auto.common.BasicAnnotationProcessor$$ExternalSyntheticLambda11
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean equals;
                equals = MoreTypes.asTypeElement(((AnnotationMirror) obj).getAnnotationType()).equals(typeElement);
                return equals;
            }
        });
        return anyMatch;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static TypeElement getEnclosingType(Element element) {
        return (TypeElement) element.accept(new SimpleElementVisitor8<TypeElement, Void>() { // from class: com.google.auto.common.BasicAnnotationProcessor.1
            public TypeElement visitType(TypeElement typeElement, Void r2) {
                return typeElement;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            public TypeElement defaultAction(Element element2, Void r2) {
                return (TypeElement) element2.getEnclosingElement().accept(this, r2);
            }

            public TypeElement visitPackage(PackageElement packageElement, Void r2) {
                throw new IllegalArgumentException();
            }
        }, (Object) null);
    }

    private static ImmutableSetMultimap<String, Element> toClassNameKeyedMultimap(SetMultimap<TypeElement, Element> setMultimap) {
        final ImmutableSetMultimap.Builder builder = ImmutableSetMultimap.builder();
        setMultimap.asMap().forEach(new BiConsumer() { // from class: com.google.auto.common.BasicAnnotationProcessor$$ExternalSyntheticLambda9
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ImmutableSetMultimap.Builder.this.putAll((ImmutableSetMultimap.Builder) ((TypeElement) obj).getQualifiedName().toString(), (Iterable) ((Collection) obj2));
            }
        });
        return builder.build();
    }

    protected static Step asStep(ProcessingStep processingStep) {
        return new ProcessingStepAsStep(processingStep);
    }

    /* JADX INFO: Access modifiers changed from: private */
    static class ProcessingStepAsStep implements Step {
        private final ImmutableMap<String, Class<? extends Annotation>> annotationsByName;
        private final ProcessingStep processingStep;

        static /* synthetic */ Class lambda$new$1(Class cls) {
            return cls;
        }

        ProcessingStepAsStep(ProcessingStep processingStep) {
            Stream stream;
            Object collect;
            this.processingStep = processingStep;
            stream = processingStep.annotations().stream();
            collect = stream.collect(MoreStreams.toImmutableMap(new java.util.function.Function() { // from class: com.google.auto.common.BasicAnnotationProcessor$ProcessingStepAsStep$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return BasicAnnotationProcessor.ProcessingStepAsStep.lambda$new$0((Class) obj);
                }
            }, new java.util.function.Function() { // from class: com.google.auto.common.BasicAnnotationProcessor$ProcessingStepAsStep$$ExternalSyntheticLambda1
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return BasicAnnotationProcessor.ProcessingStepAsStep.lambda$new$1((Class) obj);
                }
            }));
            this.annotationsByName = (ImmutableMap) collect;
        }

        static /* synthetic */ String lambda$new$0(Class cls) {
            return (String) Objects.requireNonNull(cls.getCanonicalName());
        }

        @Override // com.google.auto.common.BasicAnnotationProcessor.Step
        public Set<String> annotations() {
            return this.annotationsByName.keySet();
        }

        @Override // com.google.auto.common.BasicAnnotationProcessor.Step
        public Set<? extends Element> process(ImmutableSetMultimap<String, Element> immutableSetMultimap) {
            return this.processingStep.process(toClassKeyedMultimap(immutableSetMultimap));
        }

        private ImmutableSetMultimap<Class<? extends Annotation>, Element> toClassKeyedMultimap(SetMultimap<String, Element> setMultimap) {
            final ImmutableSetMultimap.Builder builder = ImmutableSetMultimap.builder();
            setMultimap.asMap().forEach(new BiConsumer() { // from class: com.google.auto.common.BasicAnnotationProcessor$ProcessingStepAsStep$$ExternalSyntheticLambda2
                @Override // java.util.function.BiConsumer
                public final void accept(Object obj, Object obj2) {
                    BasicAnnotationProcessor.ProcessingStepAsStep.this.m294x15ba1335(builder, (String) obj, (Collection) obj2);
                }
            });
            return builder.build();
        }

        /* renamed from: lambda$toClassKeyedMultimap$2$com-google-auto-common-BasicAnnotationProcessor$ProcessingStepAsStep, reason: not valid java name */
        /* synthetic */ void m294x15ba1335(ImmutableSetMultimap.Builder builder, String str, Collection collection) {
            Class<? extends Annotation> cls = this.annotationsByName.get(str);
            if (cls != null) {
                builder.putAll((ImmutableSetMultimap.Builder) cls, (Iterable) collection);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class ElementName {
        private final Kind kind;
        private final String name;

        private enum Kind {
            PACKAGE_NAME,
            TYPE_NAME
        }

        private ElementName(Kind kind, Name name) {
            this.kind = (Kind) Preconditions.checkNotNull(kind);
            this.name = name.toString();
        }

        static ElementName forAnnotatedElement(Element element) {
            if (element.getKind() != ElementKind.PACKAGE) {
                return new ElementName(Kind.TYPE_NAME, BasicAnnotationProcessor.getEnclosingType(element).getQualifiedName());
            }
            return new ElementName(Kind.PACKAGE_NAME, MoreElements.asPackage(element).getQualifiedName());
        }

        String name() {
            return this.name;
        }

        Optional<? extends Element> getElement(Elements elements) {
            PackageElement typeElement;
            if (this.kind == Kind.PACKAGE_NAME) {
                typeElement = elements.getPackageElement(this.name);
            } else {
                typeElement = elements.getTypeElement(this.name);
            }
            return Optional.fromNullable(typeElement);
        }

        public boolean equals(Object obj) {
            if (!(obj instanceof ElementName)) {
                return false;
            }
            ElementName elementName = (ElementName) obj;
            return this.kind == elementName.kind && this.name.equals(elementName.name);
        }

        public int hashCode() {
            return Objects.hash(this.kind, this.name);
        }
    }
}
