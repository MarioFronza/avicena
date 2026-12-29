package br.udesc.ceavi.progii.avicena.app.desktop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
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
}
