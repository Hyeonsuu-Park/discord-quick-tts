package io.github.phs314.quicktts.bot;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackages;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditEvent;
import io.github.phs314.quicktts.bot.shared.application.port.out.AuditPort;
import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import java.util.Map;
import java.util.Set;

/**
 * 바운디드 컨텍스트(speech, settings, identity, guild) 사이와 각 컨텍스트 안의 헥사고날 의존 방향을 지킨다.
 * 이름과 위치 규칙은 ADR 에 적어 두고 리뷰로 지킨다 (ADR 0032).
 * synthesis 는 따로 띄우는 서비스(apps/synthesis-service)다. 그 안의 규칙은 그 서비스의 ArchitectureTest 가 보고,
 * 여기서는 봇 서버가 synthesis 서비스를 웹 API 약속으로만 부르는지 본다 (ADR 0065).
 */
@AnalyzeClasses(packages = "io.github.phs314.quicktts.bot", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String ROOT_PACKAGE = "io.github.phs314.quicktts";
    private static final String BOT_PACKAGE = ROOT_PACKAGE + ".bot";
    private static final String API_CONTRACT_PACKAGE = ROOT_PACKAGE + ".api";
    private static final String SYNTHESIS_PACKAGE = ROOT_PACKAGE + ".synthesis";

    /**
     * 컨텍스트 지도. 왼쪽 컨텍스트가 오른쪽 컨텍스트의 공개 입구(application.port.in)를 부르거나 공개 이벤트를 받을 수 있다 (ADR 0026, ADR 0040).
     * 컨텍스트를 새로 만들면 여기에 넣어야 빌드가 통과한다.
     */
    private static final Map<String, Set<String>> CONTEXT_MAP = Map.of(
            "speech", Set.of("settings"),
            "settings", Set.of(),
            "identity", Set.of(),
            "guild", Set.of());

    /** 컨텍스트가 아닌 맨 위 패키지. shared 는 공유 커널, config 는 조립 코드다. */
    private static final Set<String> NON_CONTEXT_PACKAGES = Set.of("shared", "config");

    /** 다른 컨텍스트를 부르는 출력 어댑터(adapter.out.상대)가 그 컨텍스트의 공개 입구를 쓰는 의존. 계층 규칙에서는 빼고 아래 컨텍스트 규칙이 따로 본다. */
    private static final String OUTBOUND_ADAPTERS = "..bot.*.adapter.out..";
    private static final String PUBLIC_ENTRANCES = "..bot.*.application.port.in..";

    /** 다른 컨텍스트가 낸 공개 이벤트(application.port.in.event)를 받는 이벤트 리스너(adapter.in.event)의 의존. 이것도 아래 컨텍스트 규칙이 따로 본다. */
    private static final String EVENT_LISTENERS = "..bot.*.adapter.in.event..";
    private static final String PUBLIC_EVENTS = "..bot.*.application.port.in.event..";

    @ArchTest
    static final ArchRule speechIsHexagonal = onionArchitecture()
            .domainModels("..bot.speech.domain..")
            .applicationServices("..bot.speech.application..")
            .adapter("web", "..bot.speech.adapter.in.web..")
            .adapter("discord-command", "..bot.speech.adapter.in.discord..")
            .adapter("discord", "..bot.speech.adapter.out.discord..")
            .adapter("memory", "..bot.speech.adapter.out.memory..")
            .adapter("settings", "..bot.speech.adapter.out.settings..")
            .adapter("synthesis", "..bot.speech.adapter.out.synthesis..")
            .withOptionalLayers(true)
            // config 는 포트와 어댑터를 이어 붙이는 조립 코드라서 계층 규칙에서 뺀다.
            .ignoreDependency(resideInAPackage("..bot.config.."), alwaysTrue())
            .ignoreDependency(resideInAPackage(OUTBOUND_ADAPTERS), resideInAPackage(PUBLIC_ENTRANCES))
            .ignoreDependency(resideInAPackage(EVENT_LISTENERS), resideInAPackage(PUBLIC_EVENTS));

    @ArchTest
    static final ArchRule settingsIsHexagonal = onionArchitecture()
            .domainModels("..bot.settings.domain..")
            .applicationServices("..bot.settings.application..")
            .adapter("discord-command", "..bot.settings.adapter.in.discord..")
            .adapter("persistence", "..bot.settings.adapter.out.persistence..")
            .adapter("synthesis", "..bot.settings.adapter.out.synthesis..")
            .withOptionalLayers(true)
            .ignoreDependency(resideInAPackage("..bot.config.."), alwaysTrue())
            .ignoreDependency(resideInAPackage(OUTBOUND_ADAPTERS), resideInAPackage(PUBLIC_ENTRANCES))
            .ignoreDependency(resideInAPackage(EVENT_LISTENERS), resideInAPackage(PUBLIC_EVENTS));

    @ArchTest
    static final ArchRule identityIsHexagonal = onionArchitecture()
            .domainModels("..bot.identity.domain..")
            .applicationServices("..bot.identity.application..")
            .adapter("web", "..bot.identity.adapter.in.web..")
            .adapter("discord-command", "..bot.identity.adapter.in.discord..")
            .adapter("persistence", "..bot.identity.adapter.out.persistence..")
            .withOptionalLayers(true)
            .ignoreDependency(resideInAPackage("..bot.config.."), alwaysTrue())
            .ignoreDependency(resideInAPackage(OUTBOUND_ADAPTERS), resideInAPackage(PUBLIC_ENTRANCES))
            .ignoreDependency(resideInAPackage(EVENT_LISTENERS), resideInAPackage(PUBLIC_EVENTS));

    @ArchTest
    static final ArchRule guildIsHexagonal = onionArchitecture()
            .domainModels("..bot.guild.domain..")
            .applicationServices("..bot.guild.application..")
            .adapter("discord-command", "..bot.guild.adapter.in.discord..")
            .adapter("event-listener", "..bot.guild.adapter.in.event..")
            .adapter("scheduling", "..bot.guild.adapter.in.scheduling..")
            .adapter("discord", "..bot.guild.adapter.out.discord..")
            .adapter("event", "..bot.guild.adapter.out.event..")
            .adapter("persistence", "..bot.guild.adapter.out.persistence..")
            .adapter("config", "..bot.guild.adapter.out.config..")
            .withOptionalLayers(true)
            .ignoreDependency(resideInAPackage("..bot.config.."), alwaysTrue())
            .ignoreDependency(resideInAPackage(OUTBOUND_ADAPTERS), resideInAPackage(PUBLIC_ENTRANCES))
            .ignoreDependency(resideInAPackage(EVENT_LISTENERS), resideInAPackage(PUBLIC_EVENTS));

    /** bot 바로 아래 패키지는 컨텍스트 지도에 있는 컨텍스트이거나 shared, config 다. 지도에 없는 컨텍스트는 아래 규칙을 빠져나가기 때문이다. */
    @ArchTest
    static final ArchRule everyContextIsOnTheContextMap = classes()
            .that().resideInAPackage("..bot.*..")
            .should(new ArchCondition<>("be in a context on the context map, shared or config") {
                @Override
                public void check(JavaClass javaClass, ConditionEvents events) {
                    String top = topPackage(javaClass);
                    if (!CONTEXT_MAP.containsKey(top) && !NON_CONTEXT_PACKAGES.contains(top)) {
                        events.add(SimpleConditionEvent.violated(javaClass,
                                javaClass.getName() + " 의 컨텍스트 " + top + " 가 ArchitectureTest.CONTEXT_MAP 에 없습니다."));
                    }
                }
            });

    /**
     * 다른 컨텍스트는 컨텍스트 지도에 있을 때만, 그 공개 입구(application.port.in)로만 부른다.
     * 부르는 쪽은 서비스가 내 출력 포트로 부탁한 일을 하는 adapter.out.상대 하나뿐이다 (ADR 0026, ADR 0040).
     * 예외는 상대가 낸 공개 이벤트(application.port.in.event)를 받는 adapter.in.event 하나다. 그 리스너는 이벤트만 알고
     * 상대의 유스케이스는 부르지 않는다. 그 밖의 인바운드 어댑터, 서비스, 도메인은 다른 컨텍스트를 모른다. guild 처럼 지도에 상대가 없는 컨텍스트는 다른 컨텍스트와 서로 모른다 (ADR 0015).
     */
    @ArchTest
    static final ArchRule contextsMeetOnlyAtPublicEntrances = classes()
            .that().resideInAPackage("..bot.*..")
            .should(new ArchCondition<>("call other contexts only through their input ports from adapter.out.<context>, or receive their public events in adapter.in.event, as the context map allows") {
                @Override
                public void check(JavaClass javaClass, ConditionEvents events) {
                    String from = topPackage(javaClass);
                    if (!CONTEXT_MAP.containsKey(from)) {
                        return;
                    }
                    javaClass.getDirectDependenciesFromSelf().forEach(dependency -> {
                        JavaClass target = dependency.getTargetClass().getBaseComponentType();
                        String to = topPackage(target);
                        if (to.equals(from) || !CONTEXT_MAP.containsKey(to)) {
                            return;
                        }
                        String caller = javaClass.getPackageName();
                        String targetPackage = target.getPackageName();
                        boolean callsPublicEntrance = caller.startsWith(contextPackage(from) + ".adapter.out." + to)
                                && targetPackage.startsWith(contextPackage(to) + ".application.port.in");
                        boolean receivesPublicEvent = caller.startsWith(contextPackage(from) + ".adapter.in.event")
                                && targetPackage.startsWith(contextPackage(to) + ".application.port.in.event");
                        boolean allowed = CONTEXT_MAP.get(from).contains(to) && (callsPublicEntrance || receivesPublicEvent);
                        if (!allowed) {
                            events.add(SimpleConditionEvent.violated(javaClass, dependency.getDescription()));
                        }
                    });
                }
            });

    /**
     * synthesis 서비스는 그 웹 API 약속(libs/synthesis-contract 의 synthesis.contract)으로만 부른다. 부르는 쪽은 서비스가
     * 내 출력 포트로 부탁한 일을 하는 adapter.out.synthesis 와 HTTP 클라이언트를 만드는 config 뿐이다 (ADR 0065).
     */
    @ArchTest
    static final ArchRule synthesisServiceIsCalledOnlyThroughItsContract = noClasses()
            .that().resideOutsideOfPackages("..bot.*.adapter.out.synthesis..", "..bot.config..")
            .should().dependOnClassesThat().resideInAPackage(SYNTHESIS_PACKAGE + "..");

    @ArchTest
    static final ArchRule botUsesOnlySynthesisContract = noClasses()
            .should().dependOnClassesThat(resideInAPackage(SYNTHESIS_PACKAGE + "..")
                    .and(resideOutsideOfPackages(SYNTHESIS_PACKAGE + ".contract..")));

    @ArchTest
    static final ArchRule sharedKernelDependsOnNoContext = noClasses()
            .that().resideInAPackage("..bot.shared..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..bot.speech..", "..bot.settings..", "..bot.identity..", "..bot.guild..");

    /**
     * 인바운드 어댑터는 입력 포트로만 애플리케이션을 부른다. 서비스 구현이나 출력 포트를 직접 쓰지 않는다.
     * 감사 포트만 예외다. 인증 실패와 사용량 제한처럼 유스케이스에 닿기 전에 막힌 보안 사건은 웹 필터가 남긴다 (ADR 0080).
     */
    @ArchTest
    static final ArchRule inboundAdaptersUseOnlyInputPorts = noClasses()
            .that().resideInAPackage("..bot.*.adapter.in..")
            .should().dependOnClassesThat(resideInAnyPackage(
                            "..bot.*.application.service..", "..bot.*.application.port.out..")
                    .and(not(belongToAnyOf(AuditPort.class, AuditEvent.class))));

    /** 출력 어댑터는 입력 어댑터를 쓰지 않는다. 어댑터끼리 함께 쓰는 것은 shared 의 포트나 shared.adapter 에 둔다. */
    @ArchTest
    static final ArchRule outboundAdaptersDoNotUseInboundAdapters = noClasses()
            .that().resideInAPackage("..bot.*.adapter.out..")
            .should().dependOnClassesThat().resideInAPackage("..bot.*.adapter.in..");

    /** 설정 값은 그 값을 쓰는 어댑터 패키지에 두고, 어댑터는 config 의 설정이나 빈을 쓰지 않는다 (ADR 0023). */
    @ArchTest
    static final ArchRule adaptersDoNotUseConfig = noClasses()
            .that().resideInAPackage("..bot.*.adapter..")
            .should().dependOnClassesThat().resideInAPackage("..bot.config..");

    /**
     * 인바운드 어댑터는 애그리거트(domain 패키지 바로 아래 클래스. 예외와 오류 코드·종류는 빼고)를 쓰지 않고
     * 입력 포트의 Dto 로만 본다 (ADR 0010).
     */
    @ArchTest
    static final ArchRule inboundAdaptersDoNotUseAggregates = noClasses()
            .that().resideInAPackage("..bot.*.adapter.in..")
            .should().dependOnClassesThat(resideInAPackage("..bot.*.domain")
                    .and(not(assignableTo(Throwable.class)))
                    .and(not(assignableTo(ErrorCode.class)))
                    .and(not(JavaClass.Predicates.ENUMS)));

    /**
     * application.support 는 같은 컨텍스트의 유스케이스 서비스들이 함께 쓰는 절차 조각(인가, 조회 묶음 등)이다 (ADR 0081).
     * 서비스와 support 끼리만 쓰고, 어댑터나 다른 컨텍스트에서는 쓰지 않는다. 다른 컨텍스트는 컨텍스트 규칙이 따로 막는다.
     */
    @ArchTest
    static final ArchRule applicationSupportIsUsedOnlyByServices = classes()
            .that().resideInAPackage("..bot.*.application.support..")
            .should().onlyHaveDependentClassesThat().resideInAnyPackage(
                    "..bot.*.application.service..", "..bot.*.application.support..");

    /** support 는 유스케이스가 아니다. 입력 포트를 구현하거나 부르지 않는다 (ADR 0081). */
    @ArchTest
    static final ArchRule applicationSupportIsNotAUseCase = noClasses()
            .that().resideInAPackage("..bot.*.application.support..")
            .should().dependOnClassesThat().resideInAPackage("..bot.*.application.port.in..");

    /** 트랜잭션 경계는 유스케이스 서비스만 정한다. support 는 부르는 서비스의 트랜잭션 안에서 돈다 (ADR 0081). */
    @ArchTest
    static final ArchRule applicationSupportDoesNotOpenTransactions = noClasses()
            .that().resideInAPackage("..bot.*.application.support..")
            .should().dependOnClassesThat().resideInAPackage("org.springframework.transaction..");

    /** 서비스는 다른 서비스의 입력 포트를 부르지 않는다. 같이 쓰는 규칙은 도메인에 둔다 (ADR 0008). */
    @ArchTest
    static final ArchRule servicesDoNotUseOtherUseCases = fields()
            .that().areDeclaredInClassesThat().resideInAPackage("..bot.*.application.service..")
            .should().notHaveRawType(resideInAPackage("..bot.*.application.port.in"));

    /**
     * 위의 계층 규칙은 적어 둔 어댑터 폴더만 본다. 어댑터 폴더를 새로 만들어도 도메인과 애플리케이션은 어댑터를 모른다 (ADR 0035).
     */
    @ArchTest
    static final ArchRule domainAndApplicationDoNotKnowAdapters = noClasses()
            .that().resideInAnyPackage("..bot.*.domain..", "..bot.*.application..")
            .should().dependOnClassesThat().resideInAPackage("..bot.*.adapter..");

    /**
     * 도메인은 자바 표준 라이브러리와 도메인(공유 커널 bot.shared.domain 포함)만 쓴다.
     * 쓰면 안 되는 라이브러리를 적는 대신 써도 되는 것만 적어서, 새 라이브러리를 들여도 이 규칙은 그대로 막는다 (ADR 0035, ADR 0084).
     */
    @ArchTest
    static final ArchRule domainDependsOnlyOnJavaAndDomain = classes()
            .that().resideInAPackage("..bot.*.domain..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("java..", "..bot.*.domain..");

    /**
     * 클라이언트와 나누는 API 약속(libs/api-contract)은 웹 어댑터와 조립 코드만 안다.
     * 도메인과 애플리케이션은 자기 오류 코드를 쓰고, 공개 오류 코드로는 웹 어댑터가 바꾼다 (ADR 0084).
     */
    @ArchTest
    static final ArchRule onlyWebAdaptersUseApiContract = noClasses()
            .that().resideOutsideOfPackages("..bot.*.adapter.in.web..", "..bot.config..")
            .should().dependOnClassesThat().resideInAPackage(API_CONTRACT_PACKAGE + "..");

    /** 서비스에는 빈 등록(@Service)과 트랜잭션(@Transactional) 애너테이션만 허용한다 (ADR 0009). */
    @ArchTest
    static final ArchRule applicationUsesOnlySpringAnnotations = noClasses()
            .that().resideInAPackage("..bot.*.application..")
            .should().dependOnClassesThat(resideInAnyPackage(
                            "org.springframework..", "net.dv8tion..", "com.sedmelluq..", "club.minnced..",
                            "..bot.config..")
                    .and(resideOutsideOfPackages(
                            "org.springframework.stereotype..", "org.springframework.transaction.annotation..")));

    /** bot 바로 아래 패키지 이름. bot 밖이거나 bot 패키지에 바로 있는 클래스면 빈 문자열. */
    private static String topPackage(JavaClass javaClass) {
        String name = javaClass.getPackageName();
        if (!name.startsWith(BOT_PACKAGE + ".")) {
            return "";
        }
        String rest = name.substring(BOT_PACKAGE.length() + 1);
        int dot = rest.indexOf('.');
        return dot < 0 ? rest : rest.substring(0, dot);
    }

    private static String contextPackage(String context) {
        return BOT_PACKAGE + "." + context;
    }
}
