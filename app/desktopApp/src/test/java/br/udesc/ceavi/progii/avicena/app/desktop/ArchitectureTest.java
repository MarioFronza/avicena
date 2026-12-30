package br.udesc.ceavi.progii.avicena.app.desktop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final String ROOT = "br.udesc.ceavi.progii.avicena";

    private static final JavaClasses APPS = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(ROOT + ".app");

    @Test
    void sharedAppLogicKnowsNoUiToolkit() {
        classes()
                .that()
                .resideInAPackage(ROOT + ".app")
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(ROOT + ".app", ROOT + ".api..", "java..")
                .check(APPS);
    }

    @Test
    void screensTalkToTheApiNeverToTheServer() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".app.desktop..")
                .and()
                .doNotHaveSimpleName("Main")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        ROOT + ".infrastructure..", ROOT + ".application..", ROOT + ".domain..", "org.jooq..")
                .check(APPS);
    }

    @Test
    void screensComposeSwingComponentsInsteadOfExtendingThem() {
        classes()
                .that()
                .resideInAPackage(ROOT + ".app..")
                .and()
                .areTopLevelClasses()
                .should(new ArchCondition<JavaClass>("extend nothing") {
                    @Override
                    public void check(JavaClass type, ConditionEvents events) {
                        type.getRawSuperclass()
                                .filter(parent -> !List.of(
                                                Object.class.getName(), Record.class.getName(), Enum.class.getName())
                                        .contains(parent.getName()))
                                .ifPresent(parent -> events.add(SimpleConditionEvent.violated(
                                        type, type.getName() + " extends " + parent.getName())));
                    }
                })
                .check(APPS);
    }
}
