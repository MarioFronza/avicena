package br.udesc.ceavi.progii.avicena.infrastructure;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final String ROOT = "br.udesc.ceavi.progii.avicena";
    private static final Set<String> USE_CASE_BASES = Set.of(
            ROOT + ".application.UseCase", ROOT + ".application.UnitUseCase", ROOT + ".application.NullaryUseCase");

    private static final JavaClasses PRODUCTION = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .withImportOption(location -> !location.contains("/persistence/jooq/"))
            .importPackages(ROOT);

    @Test
    void theDomainDependsOnNothingButTheLanguage() {
        classes()
                .that()
                .resideInAPackage(ROOT + ".domain..")
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(ROOT + ".domain..", "java..")
                .check(PRODUCTION);
    }

    @Test
    void useCasesDependOnlyOnTheDomain() {
        classes()
                .that()
                .resideInAPackage(ROOT + ".application..")
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(ROOT + ".domain..", ROOT + ".application..", "java..")
                .check(PRODUCTION);
    }

    @Test
    void theApiContractDependsOnNothingButTheLanguage() {
        classes()
                .that()
                .resideInAPackage(ROOT + ".api..")
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(ROOT + ".api..", "java..")
                .check(PRODUCTION);
    }

    @Test
    void everyGatewayInterfaceLivesInTheDomain() {
        classes()
                .that()
                .areInterfaces()
                .and()
                .haveSimpleNameEndingWith("Gateway")
                .should()
                .resideInAPackage(ROOT + ".domain..")
                .check(PRODUCTION);
    }

    @Test
    void everyGatewayImplementationLivesInTheInfrastructure() {
        classes()
                .that()
                .implement(com.tngtech.archunit.base.DescribedPredicate.describe(
                        "a gateway", (JavaClass type) -> type.getSimpleName().endsWith("Gateway")))
                .should()
                .resideInAPackage(ROOT + ".infrastructure..")
                .check(PRODUCTION);
    }

    @Test
    void everyUseCaseHasADefaultImplementationInItsOwnFolder() {
        List<JavaClass> useCases = useCases();
        assertFalse(useCases.isEmpty());

        List<String> missing = useCases.stream()
                .filter(useCase -> PRODUCTION.stream()
                        .noneMatch(type -> type.getSimpleName().equals("Default" + useCase.getSimpleName())
                                && type.getPackageName().equals(useCase.getPackageName())
                                && type.isAssignableTo(useCase.getName())))
                .map(JavaClass::getName)
                .toList();

        assertEquals(List.of(), missing);
    }

    @Test
    void commandsAndOutputsLiveInTheFolderOfTheirUseCase() {
        Set<String> folders =
                useCases().stream().map(JavaClass::getPackageName).collect(java.util.stream.Collectors.toSet());

        List<String> stray = PRODUCTION.stream()
                .filter(type -> type.getPackageName().startsWith(ROOT + ".application"))
                .filter(type -> type.getSimpleName().endsWith("Command")
                        || type.getSimpleName().endsWith("Output"))
                .filter(type -> !folders.contains(type.getPackageName()))
                .map(JavaClass::getName)
                .toList();

        assertEquals(List.of(), stray);
    }

    @Test
    void controllersCallUseCasesNeverGateways() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".infrastructure.api..")
                .should()
                .dependOnClassesThat()
                .haveSimpleNameEndingWith("Gateway")
                .check(PRODUCTION);
    }

    @Test
    void onlyPersistenceTouchesTheDatabase() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".infrastructure.api..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.jooq..", "java.sql..")
                .check(PRODUCTION);
    }

    private static List<JavaClass> useCases() {
        return PRODUCTION.stream()
                .filter(type -> type.getModifiers().contains(JavaModifier.ABSTRACT))
                .filter(type -> type.getSuperclass()
                        .map(parent ->
                                USE_CASE_BASES.contains(parent.toErasure().getName()))
                        .orElse(false))
                .toList();
    }
}
