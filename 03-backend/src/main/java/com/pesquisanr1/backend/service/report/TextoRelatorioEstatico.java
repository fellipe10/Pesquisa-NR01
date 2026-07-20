package com.pesquisanr1.backend.service.report;

import java.util.List;

/**
 * Texto fixo/boilerplate do "RELATORIO TECNICO FINAL - V2.docx" (Instituto
 * DHI / Metodologia DHI(R) de Investigacao Psicossocial Organizacional -
 * MDIPO), transcrito do modelo enviado pelo consultor. Nao muda de ciclo
 * para ciclo nem de empresa para empresa (exceto onde indicado com
 * placeholder), entao fica isolado aqui em vez de gerado - so as secoes
 * realmente dependentes dos dados da pesquisa (1, 5, 6.1, 7, 8, 9.1, 10, 11)
 * sao montadas dinamicamente em DocxRelatorioBuilder/ReportService.
 *
 * Cada campo List<String> e uma lista de paragrafos (um item = um paragrafo
 * no Word); campos String simples sao paragrafo unico.
 */
public final class TextoRelatorioEstatico {

    private TextoRelatorioEstatico() {
    }

    public static final List<String> APRESENTACAO = List.of(
            "O Instituto DHI – Desenvolvimento Humano Integrado atua na promoção da saúde mental, segurança "
                    + "psicológica e desenvolvimento das organizações por meio de metodologias próprias "
                    + "fundamentadas em referenciais científicos nacionais e internacionais.",
            "A Metodologia DHI® de Investigação Psicossocial Organizacional (MDIPO) foi desenvolvida para "
                    + "subsidiar o Gerenciamento de Riscos Ocupacionais (GRO), permitindo identificar, monitorar "
                    + "e apoiar a gestão dos fatores psicossociais relacionados ao trabalho, em conformidade com "
                    + "a NR-01, NR-17, Lei nº 14.831/2024, Manual de Avaliação dos Fatores de Riscos "
                    + "Psicossociais Relacionados ao Trabalho do Ministério do Trabalho e Emprego e demais "
                    + "referenciais técnicos adotados neste relatório.",
            "Este documento possui caráter preventivo, organizacional e coletivo, destinando-se ao apoio da "
                    + "gestão na promoção de ambientes de trabalho seguros, saudáveis e sustentáveis.");

    public static final List<String> OBJETIVO = List.of(
            "O presente Relatório Técnico tem por objetivo apresentar os resultados da Investigação "
                    + "Psicossocial Organizacional realizada junto aos trabalhadores da empresa, visando "
                    + "identificar a percepção dos colaboradores acerca dos fatores psicossociais relacionados "
                    + "ao trabalho, bem como dos aspectos da organização do trabalho que possam influenciar a "
                    + "saúde, a segurança, o bem-estar e o desempenho ocupacional.",
            "A investigação foi conduzida com finalidade preventiva, coletiva e organizacional, constituindo "
                    + "importante instrumento de apoio ao processo de Gerenciamento de Riscos Ocupacionais "
                    + "(GRO), previsto na Norma Regulamentadora nº 01 (NR-01), contribuindo para a "
                    + "identificação de fatores de risco psicossociais, para a definição de medidas preventivas "
                    + "e para o aprimoramento contínuo das condições e da organização do trabalho.",
            "Os resultados apresentados neste relatório destinam-se a subsidiar tecnicamente a elaboração, "
                    + "implementação, monitoramento e revisão das ações preventivas relacionadas aos fatores de "
                    + "riscos psicossociais, fornecendo informações que auxiliem a atualização do Inventário de "
                    + "Riscos Ocupacionais e do Plano de Ação do Programa de Gerenciamento de Riscos (PGR), bem "
                    + "como o fortalecimento das práticas de promoção da saúde mental, da segurança psicológica "
                    + "e da qualidade do ambiente de trabalho.",
            "Ressalta-se que esta investigação possui caráter exclusivamente organizacional, preventivo e "
                    + "coletivo, não se constituindo em avaliação psicológica individual, diagnóstico clínico, "
                    + "perícia psicológica ou instrumento destinado à identificação de transtornos mentais ou "
                    + "condições de saúde específicas dos trabalhadores. Seus resultados refletem a percepção "
                    + "dos participantes no período de aplicação do instrumento, devendo ser analisados em "
                    + "conjunto com outros indicadores organizacionais e com a Avaliação Técnica dos Fatores de "
                    + "Riscos Psicossociais dos Cargos, realizada separadamente pelo Instituto DHI.");

    public static final List<String> FUNDAMENTACAO_INTRO = List.of(
            "A presente Investigação Psicossocial Organizacional foi desenvolvida com base nos principais "
                    + "referenciais legais, normativos e técnico-científicos relacionados à gestão dos fatores "
                    + "de riscos psicossociais no ambiente de trabalho, observando as diretrizes nacionais e "
                    + "internacionais voltadas à promoção da saúde, segurança e bem-estar dos trabalhadores.",
            "A fundamentação desta metodologia contempla os seguintes referenciais:");

    public static final List<String> NR01 = List.of(
            "A Norma Regulamentadora nº 01 estabelece as diretrizes gerais para o Gerenciamento de Riscos "
                    + "Ocupacionais (GRO), determinando que toda organização identifique os perigos existentes "
                    + "em seus processos de trabalho, avalie os riscos ocupacionais decorrentes e implemente "
                    + "medidas de prevenção adequadas.",
            "Com a atualização promovida pelo Ministério do Trabalho e Emprego, os fatores de riscos "
                    + "psicossociais relacionados ao trabalho passaram a integrar de forma expressa o processo "
                    + "de identificação de perigos e gerenciamento dos riscos ocupacionais, exigindo das "
                    + "organizações a adoção de medidas preventivas compatíveis com sua realidade operacional.",
            "Nesse contexto, a presente investigação constitui uma ferramenta complementar destinada a "
                    + "subsidiar tecnicamente a identificação, análise, monitoramento e controle dos fatores "
                    + "psicossociais relacionados à organização do trabalho, fornecendo informações relevantes "
                    + "para atualização do Inventário de Riscos Ocupacionais e do Plano de Ação do Programa de "
                    + "Gerenciamento de Riscos (PGR).");

    public static final List<String> NR17 = List.of(
            "A Norma Regulamentadora nº 17 estabelece parâmetros para adaptação das condições de trabalho às "
                    + "características psicofisiológicas dos trabalhadores, buscando proporcionar conforto, "
                    + "segurança, saúde e desempenho eficiente.",
            "Entre os aspectos previstos pela norma destacam-se a organização do trabalho, as exigências "
                    + "cognitivas, a carga mental, o ritmo de trabalho, o conteúdo das tarefas, as demandas "
                    + "organizacionais, a autonomia, as formas de controle do trabalho e demais elementos "
                    + "capazes de influenciar o bem-estar físico e mental dos trabalhadores.",
            "A presente investigação considera tais aspectos como fatores relevantes para compreensão da "
                    + "dinâmica organizacional e da percepção dos colaboradores quanto às condições "
                    + "psicossociais existentes no ambiente laboral.");

    public static final List<String> MANUAL_MTE = List.of(
            "A metodologia adotada observa as orientações constantes no Manual de Avaliação dos Fatores de "
                    + "Riscos Psicossociais Relacionados ao Trabalho, publicado pelo Ministério do Trabalho e "
                    + "Emprego, especialmente no que se refere à necessidade de identificar fatores "
                    + "organizacionais capazes de influenciar a saúde, a segurança e o desempenho dos "
                    + "trabalhadores.",
            "O Manual recomenda que a avaliação dos fatores psicossociais seja realizada por meio da "
                    + "integração de diferentes fontes de informação, incluindo a análise técnica das "
                    + "atividades, a participação dos trabalhadores, entrevistas, observações das condições de "
                    + "trabalho, indicadores organizacionais e demais evidências que permitam compreender os "
                    + "riscos existentes e subsidiar a implementação de medidas preventivas.",
            "A participação dos trabalhadores na identificação dos fatores psicossociais constitui princípio "
                    + "fundamental da metodologia adotada, considerando que a percepção dos próprios "
                    + "colaboradores representa importante fonte de informação sobre as condições reais da "
                    + "organização do trabalho.");

    public static final List<String> ISO45003 = List.of(
            "Como referência técnica complementar, esta investigação considera os princípios estabelecidos "
                    + "pela ISO 45003, primeira norma internacional voltada especificamente à gestão dos "
                    + "riscos psicossociais no ambiente de trabalho.",
            "A norma apresenta diretrizes para identificação, avaliação e gerenciamento dos fatores "
                    + "organizacionais capazes de impactar a saúde psicológica dos trabalhadores, enfatizando "
                    + "aspectos como liderança, comunicação, cultura organizacional, participação dos "
                    + "trabalhadores, carga de trabalho, reconhecimento profissional, relações interpessoais, "
                    + "mudanças organizacionais, apoio institucional e equilíbrio entre vida pessoal e "
                    + "trabalho.",
            "Embora possua caráter orientativo, a ISO 45003 representa importante referencial internacional "
                    + "para implementação de sistemas preventivos de gestão da saúde psicológica nas "
                    + "organizações.");

    public static final List<String> METODOLOGIA_DHI_3_5 = List.of(
            "A presente investigação foi realizada por meio da Metodologia DHI de Investigação Psicossocial "
                    + "Organizacional, desenvolvida pelo Instituto DHI com base na integração dos referenciais "
                    + "legais, normativos e científicos aplicáveis à gestão dos fatores psicossociais "
                    + "relacionados ao trabalho.",
            "O instrumento utilizado foi estruturado a partir de dimensões amplamente reconhecidas na "
                    + "literatura técnico-científica sobre saúde ocupacional e riscos psicossociais, "
                    + "contemplando aspectos relacionados às demandas de trabalho, organização do trabalho, "
                    + "autonomia, apoio da liderança, relações interpessoais, segurança psicológica, "
                    + "reconhecimento profissional, assédio, violência, equilíbrio entre vida pessoal e "
                    + "trabalho, saúde ocupacional e percepção institucional.",
            "A metodologia foi concebida para utilização em processos preventivos de gestão organizacional, "
                    + "permitindo identificar a percepção coletiva dos trabalhadores quanto às condições "
                    + "psicossociais existentes no ambiente laboral, subsidiando a tomada de decisões, a "
                    + "elaboração de planos de ação e o aprimoramento contínuo das práticas de gestão de "
                    + "pessoas, saúde e segurança no trabalho.",
            "Importante destacar que a Metodologia DHI possui caráter organizacional e preventivo, não se "
                    + "destinando à realização de diagnóstico psicológico individual, avaliação clínica ou "
                    + "emissão de pareceres sobre condições de saúde mental dos trabalhadores, sendo seus "
                    + "resultados interpretados em conjunto com a Avaliação Técnica dos Fatores de Riscos "
                    + "Psicossociais dos Cargos, os indicadores organizacionais disponíveis e as demais "
                    + "evidências coletadas durante o processo de gerenciamento de riscos ocupacionais.");

    public static final List<String> MDIPO_4_1 = List.of(
            "A presente Investigação Psicossocial Organizacional foi realizada por meio da Metodologia DHI® "
                    + "de Investigação Psicossocial Organizacional (MDIPO), desenvolvida pelo Instituto DHI com "
                    + "a finalidade de identificar, analisar e monitorar a percepção dos trabalhadores acerca "
                    + "dos fatores psicossociais relacionados ao trabalho, subsidiando a gestão preventiva dos "
                    + "riscos ocupacionais no contexto do Gerenciamento de Riscos Ocupacionais (GRO).",
            "A metodologia foi concebida a partir da integração de referenciais técnicos, científicos e "
                    + "normativos amplamente reconhecidos na área da saúde e segurança do trabalho, "
                    + "contemplando as diretrizes estabelecidas pela Norma Regulamentadora nº 01 (NR-01), "
                    + "Norma Regulamentadora nº 17 (NR-17), Manual de Avaliação dos Fatores de Riscos "
                    + "Psicossociais Relacionados ao Trabalho do Ministério do Trabalho e Emprego, ISO 45003 – "
                    + "Gestão da Saúde Psicológica e Segurança no Trabalho e literatura técnico-científica "
                    + "nacional e internacional relacionada à gestão dos fatores psicossociais.",
            "A MDIPO possui natureza preventiva, coletiva e organizacional, sendo destinada exclusivamente à "
                    + "identificação da percepção dos trabalhadores sobre aspectos da organização do trabalho "
                    + "capazes de influenciar sua saúde, segurança, bem-estar e desempenho ocupacional. Não se "
                    + "caracteriza como instrumento de avaliação psicológica individual, diagnóstico clínico, "
                    + "perícia psicológica ou avaliação de transtornos mentais, constituindo ferramenta de "
                    + "apoio à gestão organizacional e ao gerenciamento dos riscos ocupacionais.");

    public static final List<String> INSTRUMENTO_4_2_INTRO = List.of(
            "A coleta das informações foi realizada mediante aplicação de questionário estruturado, "
                    + "disponibilizado em formato eletrônico, preservando-se o anonimato dos participantes e "
                    + "assegurando-se a confidencialidade das informações individuais.",
            "O instrumento foi desenvolvido pelo Instituto DHI a partir da adaptação técnica de dimensões "
                    + "amplamente reconhecidas na literatura especializada em fatores psicossociais "
                    + "relacionados ao trabalho, contemplando indicadores relevantes para a realidade das "
                    + "organizações brasileiras.",
            "A estrutura do questionário foi organizada de forma a investigar a percepção dos trabalhadores "
                    + "sobre diferentes dimensões da organização do trabalho, permitindo identificar fatores "
                    + "protetivos, fatores de atenção e oportunidades de melhoria relacionadas à gestão "
                    + "psicossocial da organização.",
            "Foram avaliadas as seguintes dimensões: Demandas de Trabalho; Organização do Trabalho; Autonomia "
                    + "e Controle sobre o Trabalho; Apoio da Liderança; Relações Interpessoais; Segurança "
                    + "Psicológica; Assédio, Violência e Respeito no Ambiente de Trabalho; Equilíbrio entre "
                    + "Trabalho e Vida Pessoal; Saúde e Bem-estar Relacionados ao Trabalho; Percepção "
                    + "Institucional sobre Saúde Mental e Gestão Organizacional.",
            "As respostas foram registradas por meio de escala ordinal de frequência, permitindo análise "
                    + "quantitativa dos resultados, complementada por questões abertas destinadas à obtenção "
                    + "de informações qualitativas sobre aspectos percebidos pelos trabalhadores.");

    public static final List<String> REFERENCIAIS_CIENTIFICOS_4_2_1 = List.of(
            "A estrutura metodológica da MDIPO foi construída a partir da integração de referenciais "
                    + "amplamente reconhecidos na literatura científica nacional e internacional sobre fatores "
                    + "psicossociais relacionados ao trabalho.",
            "Embora não reproduza integralmente qualquer instrumento específico, sua elaboração foi inspirada "
                    + "em modelos consolidados de investigação dos fatores psicossociais, dentre os quais "
                    + "destacam-se: Copenhagen Psychosocial Questionnaire (COPSOQ); Copenhagen Psychosocial "
                    + "Questionnaire II (COPSOQ II); ISTAS21 – Método para Avaliação dos Fatores Psicossociais; "
                    + "HSE Management Standards Indicator Tool; Job Demand-Control-Support Model; "
                    + "Effort-Reward Imbalance Model; ISO 45003 – Occupational Health and Safety Management – "
                    + "Psychological Health and Safety at Work; Manual de Avaliação dos Fatores de Riscos "
                    + "Psicossociais Relacionados ao Trabalho – Ministério do Trabalho e Emprego; Norma "
                    + "Regulamentadora nº 01 – Gerenciamento de Riscos Ocupacionais; Norma Regulamentadora nº "
                    + "17 – Ergonomia.",
            "A integração desses referenciais permitiu desenvolver um instrumento direcionado à realidade das "
                    + "organizações brasileiras, contemplando as principais dimensões atualmente reconhecidas "
                    + "pela literatura técnico-científica como relevantes para avaliação dos fatores "
                    + "psicossociais relacionados ao trabalho.");

    public static final List<String> ESTRUTURA_CONCEITUAL_4_2_2_INTRO = List.of(
            "A metodologia organiza a investigação em dez dimensões psicossociais, representativas dos "
                    + "principais fatores organizacionais capazes de influenciar a saúde e a segurança dos "
                    + "trabalhadores.",
            "Cada dimensão representa um conjunto específico de condições da organização do trabalho, "
                    + "permitindo identificar fatores protetivos, fatores de atenção e oportunidades de "
                    + "melhoria.");

    /** Nome + descricao + base conceitual das 10 dimensoes (secao 4.2.2), na ordem do questionario. */
    public record DescricaoDimensao(String nome, String descricao, List<String> baseConceitual) {
    }

    public static final List<DescricaoDimensao> DIMENSOES = List.of(
            new DescricaoDimensao(
                    "Demandas de Trabalho",
                    "Avalia a intensidade das exigências quantitativas e cognitivas impostas ao trabalhador, "
                            + "incluindo ritmo de trabalho, volume de atividades, interrupções frequentes e "
                            + "necessidade de concentração contínua.",
                    List.of("Modelo Demanda-Controle (Karasek)", "COPSOQ", "HSE Management Standards", "NR-17")),
            new DescricaoDimensao(
                    "Organização do Trabalho",
                    "Investiga aspectos relacionados ao planejamento das atividades, definição das "
                            + "responsabilidades, clareza das informações e disponibilidade de recursos para "
                            + "execução do trabalho.",
                    List.of("NR-17", "ISO 45003", "Manual do MTE", "COPSOQ")),
            new DescricaoDimensao(
                    "Autonomia e Controle",
                    "Avalia o grau de autonomia concedido ao trabalhador para organizar suas atividades, "
                            + "participar de decisões e utilizar suas competências profissionais.",
                    List.of("Modelo Demanda-Controle", "COPSOQ", "ISO 45003")),
            new DescricaoDimensao(
                    "Liderança e Apoio",
                    "Investiga a percepção dos trabalhadores acerca do suporte oferecido pela liderança "
                            + "imediata, qualidade dos feedbacks, reconhecimento profissional e disponibilidade "
                            + "para resolução de dificuldades.",
                    List.of("COPSOQ", "HSE", "ISO 45003")),
            new DescricaoDimensao(
                    "Relações Interpessoais",
                    "Avalia a qualidade das relações estabelecidas entre colegas, cooperação, respeito mútuo "
                            + "e integração das equipes.",
                    List.of("COPSOQ", "ISTAS21", "ISO 45003")),
            new DescricaoDimensao(
                    "Segurança Psicológica",
                    "Investiga a percepção dos trabalhadores quanto à liberdade para expressar opiniões, "
                            + "comunicar erros e participar das decisões sem receio de punições injustificadas "
                            + "ou represálias.",
                    List.of("Psychological Safety (Amy Edmondson)", "ISO 45003", "Manual do MTE")),
            new DescricaoDimensao(
                    "Assédio, Violência e Respeito",
                    "Avalia a ocorrência de situações de assédio moral, humilhações, discriminação, violência "
                            + "psicológica, tratamento desigual e demais comportamentos incompatíveis com "
                            + "ambientes de trabalho saudáveis.",
                    List.of("Convenção nº 190 da OIT", "Manual do MTE", "ISO 45003", "NR-01")),
            new DescricaoDimensao(
                    "Equilíbrio entre Trabalho e Vida Pessoal",
                    "Investiga a interferência das demandas profissionais na vida familiar, recuperação após "
                            + "a jornada de trabalho e percepção de equilíbrio entre responsabilidades "
                            + "profissionais e pessoais.",
                    List.of("COPSOQ", "ISO 45003", "Literatura sobre Work-Life Balance")),
            new DescricaoDimensao(
                    "Saúde e Bem-estar",
                    "Avalia a percepção dos trabalhadores quanto aos impactos do trabalho sobre sua saúde "
                            + "física, saúde emocional e níveis de estresse ocupacional.",
                    List.of("COPSOQ", "HSE", "Manual do MTE", "ISO 45003")),
            new DescricaoDimensao(
                    "Percepção Institucional",
                    "Investiga a percepção dos colaboradores acerca do compromisso organizacional com a saúde "
                            + "mental, prevenção dos fatores psicossociais, canais de apoio e atuação "
                            + "institucional diante de problemas identificados.",
                    List.of("ISO 45003", "Manual do MTE", "Princípios de Governança em SST")));

    public static final List<String> INTEGRACAO_GRO_4_2_3 = List.of(
            "A MDIPO foi concebida para subsidiar tecnicamente o processo de Gerenciamento de Riscos "
                    + "Ocupacionais (GRO), permitindo que a percepção dos trabalhadores seja analisada em "
                    + "conjunto com a Avaliação Técnica dos Fatores de Riscos Psicossociais dos Cargos, "
                    + "indicadores organizacionais, dados de saúde ocupacional e demais evidências disponíveis "
                    + "na organização.",
            "Essa integração possibilita uma compreensão mais abrangente dos fatores psicossociais "
                    + "relacionados ao trabalho, fortalecendo a elaboração do Inventário de Riscos "
                    + "Ocupacionais, do Plano de Ação do PGR e das medidas preventivas voltadas à promoção da "
                    + "saúde, segurança e bem-estar dos trabalhadores.");

    public static final List<String> LIMITACOES_METODOLOGICAS_4_2_4 = List.of(
            "Os resultados produzidos pela MDIPO representam a percepção dos trabalhadores no período de "
                    + "aplicação da investigação, podendo sofrer influência de mudanças organizacionais, "
                    + "eventos específicos e características próprias do contexto avaliado.",
            "Por essa razão, recomenda-se que seus resultados sejam interpretados de forma integrada com "
                    + "outras fontes de informação organizacional, incluindo a Avaliação Técnica dos Fatores "
                    + "de Riscos Psicossociais dos Cargos, entrevistas, indicadores de saúde ocupacional, "
                    + "registros de acidentes, absenteísmo, rotatividade, afastamentos previdenciários e "
                    + "demais evidências pertinentes ao processo de gestão dos riscos ocupacionais.");

    public static final List<String> PROCEDIMENTOS_APLICACAO_4_3 = List.of(
            "A aplicação do instrumento ocorreu em ambiente eletrônico, por meio de formulário digital "
                    + "disponibilizado aos colaboradores da organização durante o período definido para coleta "
                    + "dos dados.",
            "A participação dos trabalhadores ocorreu de forma voluntária, preservando-se o anonimato dos "
                    + "respondentes, não sendo coletadas informações que permitissem sua identificação "
                    + "individual, garantindo-se a confidencialidade das respostas e incentivando a livre "
                    + "manifestação da percepção dos participantes.",
            "As informações obtidas foram consolidadas exclusivamente para fins estatísticos e "
                    + "organizacionais, sendo analisadas de forma coletiva, sem qualquer finalidade de "
                    + "avaliação individual de desempenho ou emissão de juízo sobre trabalhadores específicos.");

    public static final List<String> TRATAMENTO_DADOS_4_4 = List.of(
            "Após o encerramento da coleta, os dados foram submetidos à análise estatística descritiva, "
                    + "contemplando a distribuição das frequências das respostas, identificação de tendências "
                    + "predominantes e análise comparativa entre as diferentes dimensões investigadas.",
            "As questões abertas foram submetidas à análise qualitativa por categorização temática, "
                    + "permitindo identificar padrões recorrentes, fatores de atenção e sugestões apresentadas "
                    + "pelos colaboradores.",
            "A interpretação técnica dos resultados considerou, de forma integrada: os indicadores "
                    + "quantitativos obtidos nas respostas ao questionário; a análise qualitativa dos relatos "
                    + "espontâneos dos trabalhadores; os princípios de gerenciamento dos fatores de riscos "
                    + "psicossociais previstos na legislação vigente; a experiência técnica do profissional "
                    + "responsável pela investigação.",
            "Os resultados foram consolidados em dimensões temáticas, possibilitando uma análise "
                    + "organizacional dos fatores psicossociais relacionados ao trabalho e subsidiando a "
                    + "elaboração de recomendações técnicas voltadas ao fortalecimento das ações preventivas "
                    + "da organização.");

    public static final List<String> INTEGRACAO_AVALIACAO_CARGOS_4_5 = List.of(
            "A Metodologia DHI® prevê que a Investigação Psicossocial Organizacional seja interpretada de "
                    + "forma complementar à Avaliação Técnica dos Fatores de Riscos Psicossociais dos Cargos, "
                    + "quando esta também for realizada.",
            "Enquanto a Avaliação Técnica dos Cargos identifica os fatores de risco potenciais inerentes às "
                    + "atividades e à organização do trabalho, a Investigação Psicossocial Organizacional "
                    + "evidencia a percepção dos trabalhadores acerca desses fatores em sua experiência "
                    + "cotidiana.",
            "A análise integrada dessas duas fontes de informação possibilita maior consistência na "
                    + "identificação dos fatores de riscos psicossociais relacionados ao trabalho, "
                    + "fortalecendo o processo de gerenciamento dos riscos ocupacionais, a definição de "
                    + "prioridades de intervenção e a elaboração de medidas preventivas alinhadas à realidade "
                    + "da organização.");

    public static final List<String> CARACTERIZACAO_AMOSTRA_5_INTRO_2 = List.of(
            "A caracterização da amostra tem por finalidade contextualizar os resultados obtidos, permitindo "
                    + "compreender a distribuição dos participantes segundo variáveis organizacionais "
                    + "relevantes e avaliar a representatividade das informações coletadas.",
            "Ressalta-se que a participação ocorreu de forma voluntária, mediante resposta eletrônica ao "
                    + "questionário disponibilizado pela organização, preservando-se integralmente o anonimato "
                    + "dos respondentes e a confidencialidade das informações individuais.",
            "As análises apresentadas neste relatório refletem exclusivamente a percepção coletiva dos "
                    + "trabalhadores participantes no período de aplicação da investigação, não sendo possível "
                    + "identificar individualmente qualquer colaborador.",
            "A seguir são apresentados os principais indicadores de caracterização da amostra.");

    public static final List<String> SINTESE_AMOSTRA_5_8 = List.of(
            "Os dados apresentados demonstram que a investigação contemplou colaboradores pertencentes a "
                    + "diferentes setores, cargos, unidades e tempos de empresa, proporcionando uma visão "
                    + "abrangente da percepção dos trabalhadores acerca dos fatores psicossociais relacionados "
                    + "ao trabalho.",
            "A diversidade da amostra contribui para maior representatividade dos resultados obtidos, "
                    + "permitindo que as análises apresentadas neste relatório reflitam, de forma consistente, "
                    + "a percepção coletiva dos participantes sobre as condições organizacionais investigadas.",
            "Os resultados das próximas seções deverão ser interpretados considerando as características da "
                    + "amostra descritas neste capítulo, bem como as particularidades da organização "
                    + "avaliada.");

    public static final List<String> PAINEL_GERAL_6_INTRO = List.of(
            "A presente seção apresenta uma visão consolidada dos resultados obtidos por meio da aplicação "
                    + "da Metodologia DHI® de Investigação Psicossocial Organizacional (MDIPO), sintetizando a "
                    + "percepção coletiva dos trabalhadores acerca dos fatores psicossociais relacionados ao "
                    + "trabalho investigados nesta organização.",
            "Os resultados estão organizados por dimensões temáticas, permitindo uma visualização objetiva "
                    + "dos aspectos avaliados durante a investigação e facilitando a identificação dos "
                    + "principais pontos fortes e das oportunidades de melhoria relacionadas ao ambiente "
                    + "organizacional.",
            "Este capítulo possui caráter exclusivamente descritivo, apresentando os resultados consolidados "
                    + "da investigação sem interpretação técnica individualizada. A análise crítica dos "
                    + "achados, sua integração com os demais indicadores organizacionais e as recomendações "
                    + "decorrentes encontram-se desenvolvidas no Capítulo 9 – Análise Técnica Integrada.",
            "Os resultados aqui apresentados representam a percepção coletiva dos colaboradores participantes "
                    + "no momento da realização da investigação, constituindo importante subsídio para o "
                    + "processo de monitoramento contínuo dos fatores psicossociais relacionados ao trabalho "
                    + "no âmbito do Gerenciamento de Riscos Ocupacionais (GRO).");

    public static final List<String> SINTESE_TECNICA_RESULTADOS_6_2 = List.of(
            "A consolidação dos resultados evidencia a distribuição da percepção dos trabalhadores entre as "
                    + "diferentes dimensões investigadas, permitindo identificar aquelas que apresentam melhor "
                    + "desempenho organizacional e aquelas que demandam maior acompanhamento pela gestão.",
            "Esta visão geral constitui um panorama inicial da investigação psicossocial e serve como base "
                    + "para a análise técnica apresentada no Capítulo 9, no qual os resultados são "
                    + "interpretados de forma integrada às características organizacionais, aos fatores de "
                    + "riscos psicossociais identificados e às recomendações de melhoria propostas.");

    public static final List<String> ANALISE_TECNICA_INTEGRADA_9_INTRO = List.of(
            "A presente análise técnica integra os resultados obtidos por meio da Metodologia DHI® de "
                    + "Investigação Psicossocial Organizacional (MDIPO), considerando a percepção coletiva dos "
                    + "trabalhadores acerca dos fatores psicossociais relacionados ao trabalho investigados "
                    + "durante o período de aplicação do instrumento.",
            "A interpretação dos resultados foi realizada de forma sistêmica, buscando compreender não apenas "
                    + "as respostas individuais às questões do questionário, mas principalmente os padrões "
                    + "organizacionais evidenciados pelas diferentes dimensões avaliadas, permitindo "
                    + "identificar fatores protetivos, fatores de atenção e oportunidades de aprimoramento das "
                    + "práticas de gestão organizacional.",
            "A análise dos fatores psicossociais deve considerar que esses elementos decorrem da interação "
                    + "entre a organização do trabalho, os processos de gestão, as relações interpessoais, as "
                    + "condições de execução das atividades e a percepção dos trabalhadores acerca dessas "
                    + "condições. Dessa forma, os resultados apresentados neste relatório não representam "
                    + "características individuais dos colaboradores, mas sim indicadores organizacionais que "
                    + "subsidiam o processo de gerenciamento preventivo dos riscos ocupacionais.",
            "De modo geral, a investigação permitiu identificar os principais aspectos que influenciam a "
                    + "experiência dos trabalhadores em relação às condições psicossociais do ambiente "
                    + "laboral, evidenciando tanto elementos favoráveis à promoção da saúde e do bem-estar "
                    + "quanto fatores que podem demandar ações preventivas ou de melhoria contínua.",
            "As dimensões classificadas como Muito Favoráveis demonstram que as práticas organizacionais "
                    + "atualmente adotadas têm sido percebidas positivamente pelos trabalhadores, representando "
                    + "fatores protetivos importantes para manutenção de um ambiente de trabalho saudável, "
                    + "seguro e produtivo.",
            "As dimensões classificadas como favoráveis indicam condições organizacionais satisfatórias, "
                    + "recomendando-se a continuidade das práticas existentes, associada ao monitoramento "
                    + "periódico de seus indicadores, de forma a garantir sua manutenção ao longo do tempo.",
            "As dimensões classificadas como Atenção representam oportunidades de melhoria relacionadas à "
                    + "organização do trabalho, aos processos de gestão, à liderança, à comunicação, às "
                    + "relações interpessoais ou a outros fatores psicossociais investigados. Embora não "
                    + "representem, isoladamente, situações críticas, indicam aspectos que merecem "
                    + "acompanhamento sistemático e implementação de medidas preventivas voltadas ao "
                    + "fortalecimento das condições organizacionais.",
            "Quando identificadas dimensões classificadas como Preocupantes, recomenda-se que estas sejam "
                    + "priorizadas no Plano de Ação da organização, mediante análise detalhada de suas "
                    + "possíveis causas, definição de medidas corretivas, estabelecimento de responsáveis, "
                    + "prazos para implementação e monitoramento contínuo da eficácia das ações adotadas.",
            "Importante destacar que os fatores psicossociais relacionados ao trabalho apresentam natureza "
                    + "dinâmica, podendo sofrer alterações em decorrência de mudanças organizacionais, "
                    + "processos de reestruturação, crescimento da empresa, alterações nas equipes, "
                    + "modificações nos processos produtivos ou outros fatores inerentes ao ambiente "
                    + "organizacional. Por essa razão, a investigação psicossocial deve ser compreendida como "
                    + "parte de um processo contínuo de monitoramento e melhoria das condições de trabalho, e "
                    + "não como uma avaliação pontual e definitiva.",
            "Os resultados obtidos nesta investigação deverão ser interpretados de forma integrada com os "
                    + "demais indicadores organizacionais disponíveis, tais como índices de absenteísmo, "
                    + "afastamentos previdenciários, acidentes de trabalho, rotatividade de pessoal, registros "
                    + "disciplinares, indicadores de saúde ocupacional, informações do Serviço Especializado em "
                    + "Segurança e Medicina do Trabalho (SESMT), dados do Programa de Controle Médico de Saúde "
                    + "Ocupacional (PCMSO), informações do Programa de Gerenciamento de Riscos (PGR), bem como, "
                    + "quando realizada, a Avaliação Técnica dos Fatores de Riscos Psicossociais dos Cargos "
                    + "conduzida pelo Instituto DHI.",
            "Essa integração possibilita uma compreensão mais abrangente da realidade organizacional, "
                    + "fortalecendo a identificação dos fatores de riscos psicossociais relacionados ao "
                    + "trabalho e subsidiando decisões mais assertivas quanto à definição de prioridades, "
                    + "elaboração de planos de ação e implementação de medidas preventivas voltadas à promoção "
                    + "da saúde, segurança, bem-estar e qualidade de vida no trabalho.");

    public static final List<String> LIMITACOES_12 = List.of(
            "A presente Investigação Psicossocial Organizacional foi realizada com base na percepção dos "
                    + "trabalhadores participantes, considerando exclusivamente as informações obtidas durante "
                    + "o período de aplicação do instrumento, bem como os procedimentos metodológicos "
                    + "descritos neste relatório.",
            "Os resultados apresentados refletem a percepção coletiva dos colaboradores acerca dos fatores "
                    + "psicossociais relacionados ao trabalho existentes no momento da coleta dos dados, "
                    + "podendo sofrer alterações em decorrência de mudanças organizacionais, modificações na "
                    + "estrutura da empresa, alterações nos processos de trabalho, substituição de lideranças, "
                    + "reorganizações internas, implementação de novas políticas de gestão ou quaisquer outros "
                    + "eventos capazes de influenciar o ambiente organizacional.",
            "A participação dos colaboradores ocorreu de forma voluntária e anônima, sendo as análises "
                    + "realizadas exclusivamente em nível coletivo, não sendo possível identificar "
                    + "individualmente os respondentes nem estabelecer conclusões específicas sobre "
                    + "trabalhadores, equipes ou gestores isoladamente.",
            "Este relatório possui natureza exclusivamente preventiva, organizacional e coletiva, não "
                    + "constituindo avaliação psicológica individual, diagnóstico clínico, perícia psicológica, "
                    + "exame ocupacional ou instrumento destinado à identificação de transtornos mentais, "
                    + "doenças relacionadas ao trabalho ou estabelecimento de nexo causal entre condições de "
                    + "saúde e atividades laborais.",
            "A interpretação dos resultados deve ocorrer de forma integrada com outras fontes de informação "
                    + "da organização, incluindo indicadores de saúde e segurança, dados do Programa de "
                    + "Gerenciamento de Riscos (PGR), Programa de Controle Médico de Saúde Ocupacional (PCMSO), "
                    + "informações do Serviço Especializado em Segurança e Medicina do Trabalho (SESMT), "
                    + "registros de absenteísmo, rotatividade, acidentes de trabalho, afastamentos "
                    + "previdenciários e demais evidências pertinentes ao processo de gerenciamento dos riscos "
                    + "ocupacionais.",
            "Quando realizada, recomenda-se que a presente investigação seja interpretada em conjunto com a "
                    + "Avaliação Técnica dos Fatores de Riscos Psicossociais dos Cargos desenvolvida pelo "
                    + "Instituto DHI, possibilitando uma análise integrada entre os fatores de risco potenciais "
                    + "inerentes às atividades e a percepção dos trabalhadores acerca das condições "
                    + "psicossociais existentes na organização.",
            "As recomendações constantes neste relatório representam orientações técnicas fundamentadas nas "
                    + "evidências coletadas durante a investigação e têm por finalidade subsidiar a tomada de "
                    + "decisão da organização, cabendo à empresa definir, implementar, acompanhar e avaliar as "
                    + "medidas preventivas consideradas pertinentes à sua realidade operacional, observadas as "
                    + "exigências legais e normativas aplicáveis.",
            "Este relatório é válido para as condições organizacionais existentes na data de sua elaboração, "
                    + "recomendando-se sua atualização sempre que ocorrerem mudanças significativas na "
                    + "organização do trabalho, alterações relevantes nos processos organizacionais, "
                    + "modificações estruturais ou conforme cronograma de monitoramento estabelecido pela "
                    + "organização no âmbito do Gerenciamento de Riscos Ocupacionais (GRO).");

    public static final String RECOMENDACAO_REAVALIACAO =
            "Recomenda-se a reavaliação em até 12 meses ou antes, caso ocorram alterações significativas na "
                    + "organização do trabalho, conforme previsto no processo de gerenciamento contínuo dos "
                    + "riscos ocupacionais.";

    /** Secao 13 - "%s" e substituido pelo nome fantasia/razao social da empresa. */
    public static final String ENCERRAMENTO_13_TEMPLATE =
            "O instituto DHi agradece à %s pela confiança depositada na realização desta Investigação "
                    + "Psicossocial Organizacional. Reitera seu compromisso com a promoção da saúde mental, da "
                    + "segurança psicológica e da melhoria contínua das condições de trabalho, colocando-se à "
                    + "disposição para apoiar a implementação das ações preventivas decorrentes deste "
                    + "relatório, bem como futuras reavaliações, monitoramento e programas de desenvolvimento "
                    + "organizacional.";

    public static final List<String> RESPONSABILIDADE_TECNICA_14_INTRO = List.of(
            "O presente Relatório Técnico de Investigação Psicossocial Organizacional foi elaborado de acordo "
                    + "com os princípios técnicos e científicos aplicáveis à Psicologia Organizacional e do "
                    + "Trabalho, às normas de Saúde e Segurança do Trabalho e aos referenciais metodológicos "
                    + "descritos neste documento.",
            "A condução da investigação, a análise dos dados e a interpretação técnica dos resultados foram "
                    + "realizadas sob a responsabilidade do profissional abaixo identificado, observando os "
                    + "princípios éticos da profissão, a legislação vigente e as diretrizes da Metodologia "
                    + "DHI® de Investigação Psicossocial Organizacional (MDIPO).");

    public static final List<String> REFERENCIAS = List.of(
            "AMY EDMONDSON. The Fearless Organization: Creating Psychological Safety in the Workplace for "
                    + "Learning, Innovation, and Growth. Hoboken: John Wiley & Sons, 2019.",
            "BRASIL. Lei nº 14.831, de 27 de março de 2024. Institui o Certificado Empresa Promotora da Saúde "
                    + "Mental. Diário Oficial da União, Brasília, DF, 28 mar. 2024.",
            "BRASIL. Ministério do Trabalho e Emprego. Manual de Avaliação dos Fatores de Riscos Psicossociais "
                    + "Relacionados ao Trabalho. Brasília: MTE, 2025.",
            "BRASIL. Ministério do Trabalho e Emprego. Norma Regulamentadora nº 01 – Disposições Gerais e "
                    + "Gerenciamento de Riscos Ocupacionais (GRO). Brasília: MTE.",
            "BRASIL. Ministério do Trabalho e Emprego. Norma Regulamentadora nº 17 – Ergonomia. Brasília: MTE.",
            "COX, T.; GRIFFITHS, A.; RIAL-GONZÁLEZ, E. Research on Work-related Stress. Luxembourg: European "
                    + "Agency for Safety and Health at Work, 2000.",
            "EUROPEAN AGENCY FOR SAFETY AND HEALTH AT WORK (EU-OSHA). Psychosocial Risks and Mental Health at "
                    + "Work. Luxembourg: EU-OSHA.",
            "INTERNATIONAL LABOUR ORGANIZATION (ILO). Guidelines on Occupational Safety and Health Management "
                    + "Systems (ILO-OSH 2001). Geneva: ILO, 2001.",
            "INTERNATIONAL LABOUR ORGANIZATION (ILO). Violence and Harassment Convention, 2019 (No. 190). "
                    + "Geneva: ILO, 2019.",
            "INTERNATIONAL ORGANIZATION FOR STANDARDIZATION. ISO 45001:2018 – Occupational Health and Safety "
                    + "Management Systems – Requirements with Guidance for Use. Geneva: ISO, 2018.",
            "INTERNATIONAL ORGANIZATION FOR STANDARDIZATION. ISO 45003:2021 – Occupational Health and Safety "
                    + "Management – Psychological Health and Safety at Work – Guidelines for Managing "
                    + "Psychosocial Risks. Geneva: ISO, 2021.",
            "JOHNSON, S.; COOPER, C.; CARTWRIGHT, S. et al. The Experience of Work-related Stress Across "
                    + "Occupations. Journal of Managerial Psychology.",
            "KARASEK, R. A. Job Demands, Job Decision Latitude, and Mental Strain: Implications for Job "
                    + "Redesign. Administrative Science Quarterly, v. 24, n. 2, p. 285-308, 1979.",
            "KARASEK, R. A.; THEORELL, T. Healthy Work: Stress, Productivity, and the Reconstruction of "
                    + "Working Life. New York: Basic Books, 1990.",
            "KRISTENSEN, T. S.; HANNERZ, H.; HØGH, A.; BORRITZ, M. The Copenhagen Psychosocial Questionnaire – "
                    + "A Tool for the Assessment and Improvement of the Psychosocial Work Environment. "
                    + "Scandinavian Journal of Work, Environment & Health, v. 31, n. 6, p. 438-449, 2005.",
            "MONCADA, S.; LLORENS, C.; NAVARRO, A.; KRISTENSEN, T. S. ISTAS21 (CoPsoQ): Manual para la "
                    + "Evaluación de Riesgos Psicosociales en el Trabajo. Barcelona: Instituto Sindical de "
                    + "Trabajo, Ambiente y Salud (ISTAS), 2005.",
            "NATIONAL RESEARCH CENTRE FOR THE WORKING ENVIRONMENT (NFA). Copenhagen Psychosocial Questionnaire "
                    + "(COPSOQ). Copenhagen: NFA.",
            "PEJTERSEN, J. H.; KRISTENSEN, T. S.; BORG, V.; BJØRNER, J. B. The Second Version of the "
                    + "Copenhagen Psychosocial Questionnaire (COPSOQ II). Scandinavian Journal of Public "
                    + "Health, v. 38, Suppl. 3, p. 8-24, 2010.",
            "SIEGRIST, J. Adverse Health Effects of High-Effort/Low-Reward Conditions. Journal of Occupational "
                    + "Health Psychology, v. 1, n. 1, p. 27-41, 1996.",
            "WORLD HEALTH ORGANIZATION (WHO). Guidelines on Mental Health at Work. Geneva: WHO, 2022.",
            "WORLD HEALTH ORGANIZATION (WHO). Mental Health at Work. Geneva: WHO.",
            "SILVA, L. S.; et al. Adaptação transcultural do Copenhagen Psychosocial Questionnaire (COPSOQ II) "
                    + "para utilização no Brasil.");
}
