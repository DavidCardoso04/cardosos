package com.cardosos.portfolio.internal;

import com.cardosos.portfolio.PortfolioApi;
import com.cardosos.portfolio.domain.Experience;
import com.cardosos.portfolio.domain.ExperienceRepository;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProfileRepository;
import com.cardosos.portfolio.domain.ProjectRepository;
import com.cardosos.portfolio.domain.TechStackRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Component
class PortfolioApiImpl implements PortfolioApi {

    private static final DateTimeFormatter MES_ANO = DateTimeFormatter.ofPattern("MM/yyyy");

    private final ExperienceRepository experiences;
    private final TechStackRepository stack;
    private final ProjectRepository projects;
    private final ProfileRepository profiles;

    PortfolioApiImpl(ExperienceRepository experiences, TechStackRepository stack,
                     ProjectRepository projects, ProfileRepository profiles) {
        this.experiences = experiences;
        this.stack = stack;
        this.projects = projects;
        this.profiles = profiles;
    }

    /**
     * Sem perfil na base de dados nao ha nome nenhum a dizer. O prompt trata o vazio: e
     * melhor um assistente sem nome do que um assistente com o nome errado.
     */
    @Override
    @Transactional(readOnly = true)
    public String ownerName() {
        return profiles.carregar().map(p -> p.getOwnerName()).orElse("");
    }

    @Override
    @Transactional(readOnly = true)
    public String knowledgeBaseAsText() {
        StringBuilder sb = new StringBuilder();

        sb.append("PERCURSO\n");
        for (Experience e : experiences.findAllByOrderByStartDateDesc()) {
            sb.append("- [").append(e.getKind()).append("] ")
              .append(e.getRole()).append(" — ").append(e.getOrganization());
            if (e.getLocation() != null) {
                sb.append(" (").append(e.getLocation()).append(")");
            }
            sb.append(", ").append(e.getStartDate().format(MES_ANO)).append(" a ")
              .append(e.getEndDate() == null ? "atual" : e.getEndDate().format(MES_ANO)).append(".");
            // Descricao ausente fica ausente — nunca substituida por texto de preenchimento.
            if (e.getDescriptionPt() != null && !e.getDescriptionPt().isBlank()) {
                sb.append(" ").append(e.getDescriptionPt());
            }
            sb.append("\n");
        }

        sb.append("\nSTACK\n");
        sb.append(stack.findByVisibleTrueOrderBySortOrderAscNameAsc().stream()
                .map(t -> t.getName() + " (" + t.getCategory() + ")")
                .collect(Collectors.joining(", ")));

        sb.append("\n\nPROJETOS\n");
        for (Project p : projects.findByHiddenFalseOrderBySortOrderAscPushedAtDesc()) {
            sb.append("- ").append(p.getName());
            String desc = p.getDescriptionPt() != null ? p.getDescriptionPt() : p.getDescription();
            if (desc != null && !desc.isBlank()) {
                sb.append(": ").append(desc);
            }
            if (p.getPrimaryLanguage() != null) {
                sb.append(" [").append(p.getPrimaryLanguage()).append("]");
            }
            sb.append("\n");
        }

        profiles.carregar().ifPresent(perfil -> {
            String motivacoes = perfil.getMotivationsPt();
            if (motivacoes != null && !motivacoes.isBlank()) {
                sb.append("\nMOTIVAÇÕES\n");
                for (String linha : motivacoes.split("\\R")) {
                    String texto = linha.trim();
                    if (!texto.isBlank()) {
                        sb.append("- ").append(texto).append("\n");
                    }
                }
            }
            String fora = perfil.getBeyondCodePt();
            if (fora != null && !fora.isBlank()) {
                sb.append("\nFORA DO CÓDIGO\n").append(fora).append("\n");
            }
        });

        return sb.toString();
    }
}
