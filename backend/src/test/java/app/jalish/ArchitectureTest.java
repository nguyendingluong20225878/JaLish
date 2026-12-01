package app.jalish;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "app.jalish", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
    @ArchTest
    static final ArchRule domain_is_framework_free =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework..", "jakarta..", "javax.persistence..",
                            "org.hibernate..", "org.postgresql..", "java.sql..", "javax.sql..",
                            "..api..", "..infrastructure..");

    @ArchTest
    static final ArchRule application_does_not_depend_on_outer_layers =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..api..", "..infrastructure..", "org.springframework..",
                            "jakarta..", "java.sql..", "javax.sql..");

    @ArchTest
    static final ArchRule api_uses_application_not_persistence =
            noClasses().that().resideInAPackage("..api..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..domain..", "..infrastructure..", "org.springframework.jdbc..",
                            "org.springframework.dao..", "org.springframework.transaction..",
                            "java.sql..", "javax.sql..");

    @ArchTest
    static final ArchRule infrastructure_does_not_depend_on_api =
            noClasses().that().resideInAPackage("..infrastructure..")
                    .should().dependOnClassesThat().resideInAPackage("..api..");
}
