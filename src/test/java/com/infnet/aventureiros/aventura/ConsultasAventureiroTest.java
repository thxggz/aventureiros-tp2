package com.infnet.aventureiros.aventura;

import com.infnet.aventureiros.audit.entity.Organization;
import com.infnet.aventureiros.audit.entity.Usuario;
import com.infnet.aventureiros.audit.repository.OrganizationRepository;
import com.infnet.aventureiros.audit.repository.UsuarioRepository;
import com.infnet.aventureiros.aventura.entity.*;
import com.infnet.aventureiros.aventura.repository.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("Parte 3 — Consultas Operacionais e Relatórios")
class ConsultasAventureiroTest {

    @Autowired private AventureiroRepository aventureiroRepo;
    @Autowired private MissaoRepository missaoRepo;
    @Autowired private ParticipacaoMissaoRepository participacaoRepo;
    @Autowired private CompanheiroRepository companheiroRepo;
    @Autowired private OrganizationRepository orgRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private EntityManager entityManager;

    private Organization org;
    private Usuario usuario;
    private Aventureiro av1, av2;
    private Missao missao;

    @BeforeEach
    void setup() {
        participacaoRepo.deleteAll();
        companheiroRepo.deleteAll();
        aventureiroRepo.deleteAll();
        missaoRepo.deleteAll();

        org = orgRepo.findAll().get(0);
        usuario = usuarioRepo.findByOrganizacaoId(org.getId()).get(0);

        av1 = aventureiroRepo.save(Aventureiro.builder()
                .organizacao(org).usuarioCadastro(usuario)
                .nome("Gandalf").classe(ClasseAventureiro.MAGO).nivel(10).ativo(true).build());

        av2 = aventureiroRepo.save(Aventureiro.builder()
                .organizacao(org).usuarioCadastro(usuario)
                .nome("Aragorn").classe(ClasseAventureiro.GUERREIRO).nivel(5).ativo(true).build());

        companheiroRepo.save(Companheiro.builder()
                .aventureiro(av1).nome("Cinza").especie(EspecieCompanheiro.AGUIA).indiceLealdade(95).build());

        missao = missaoRepo.save(Missao.builder()
                .organizacao(org).titulo("Destruir o Anel")
                .nivelPerigo(NivelPerigo.MORTAL).status(StatusMissao.EM_ANDAMENTO).build());

        ParticipacaoMissaoId id1 = new ParticipacaoMissaoId(missao.getId(), av1.getId());
        participacaoRepo.save(ParticipacaoMissao.builder()
                .id(id1).missao(missao).aventureiro(av1)
                .papelMissao(PapelMissao.LIDER).recompensaOuro(new BigDecimal("500.00")).mvp(true).build());

        ParticipacaoMissaoId id2 = new ParticipacaoMissaoId(missao.getId(), av2.getId());
        participacaoRepo.save(ParticipacaoMissao.builder()
                .id(id2).missao(missao).aventureiro(av2)
                .papelMissao(PapelMissao.COMBATENTE).recompensaOuro(new BigDecimal("200.00")).mvp(false).build());

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("Deve listar aventureiros com filtros de classe e nível mínimo")
    void deveListarComFiltros() {
        PageRequest pageable = PageRequest.of(0, 10, Sort.by("nome"));
        Page<Aventureiro> resultado = aventureiroRepo.findWithFilters(true, ClasseAventureiro.MAGO, 1, pageable);
        assertThat(resultado.getContent()).isNotEmpty();
        resultado.getContent().forEach(a ->
                System.out.println(">>> " + a.getNome() + " | " + a.getClasse() + " | Nível " + a.getNivel()));
    }

    @Test
    @DisplayName("Deve realizar busca textual parcial por nome")
    void deveBuscarPorNomeParcial() {
        PageRequest pageable = PageRequest.of(0, 10, Sort.by("nome"));
        Page<Aventureiro> resultado = aventureiroRepo.findByNomeContainingIgnoreCase("and", pageable);
        assertThat(resultado.getContent()).isNotEmpty();
        System.out.println(">>> Busca 'and' retornou: " + resultado.getTotalElements() + " resultado(s)");
    }

    @Test
    @DisplayName("Deve retornar perfil completo do aventureiro com companheiro e missões")
    void deveRetornarPerfilCompleto() {
        Optional<Aventureiro> resultado = aventureiroRepo.findByIdCompleto(av1.getId());
        assertThat(resultado).isPresent();
        Aventureiro a = resultado.get();
        System.out.println(">>> Aventureiro: " + a.getNome());
        System.out.println("    Companheiro: " + (a.getCompanheiro() != null ? a.getCompanheiro().getNome() : "nenhum"));
        System.out.println("    Participações: " + a.getParticipacoes().size());
        assertThat(a.getCompanheiro()).isNotNull();
        assertThat(a.getParticipacoes()).isNotEmpty();
    }

    @Test
    @DisplayName("Deve retornar aventureiro sem companheiro sem erro")
    void deveRetornarAventureiroSemCompanheiro() {
        Optional<Aventureiro> resultado = aventureiroRepo.findByIdCompleto(av2.getId());
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getCompanheiro()).isNull();
        System.out.println(">>> Aventureiro sem companheiro retornou corretamente.");
    }

    @Test
    @DisplayName("Deve retornar missão com lista de participantes")
    void deveRetornarMissaoComParticipantes() {
        Optional<Missao> resultado = missaoRepo.findByIdComParticipantes(missao.getId());
        assertThat(resultado).isPresent();
        Missao m = resultado.get();
        assertThat(m.getParticipacoes()).hasSize(2);
        System.out.println(">>> Missão: " + m.getTitulo());
        m.getParticipacoes().forEach(p ->
                System.out.println("    " + p.getAventureiro().getNome()
                        + " | " + p.getPapelMissao()
                        + " | Ouro: " + p.getRecompensaOuro()
                        + " | MVP: " + p.getMvp()));
    }

    @Test
    @DisplayName("Deve retornar missão sem participantes sem erro")
    void deveRetornarMissaoSemParticipantes() {
        Missao vazia = missaoRepo.save(Missao.builder()
                .organizacao(org).titulo("Missão Vazia")
                .nivelPerigo(NivelPerigo.FACIL).status(StatusMissao.PLANEJADA).build());
        entityManager.flush();
        entityManager.clear();
        Optional<Missao> resultado = missaoRepo.findByIdComParticipantes(vazia.getId());
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getParticipacoes()).isEmpty();
        System.out.println(">>> Missão sem participantes retornou lista vazia corretamente.");
    }

    @Test
    @DisplayName("Deve gerar ranking de participação sem duplicidade")
    void deveGerarRankingParticipacao() {
        List<Object[]> ranking = participacaoRepo.findRankingParticipacao(null, null, null);
        assertThat(ranking).isNotEmpty();
        System.out.println(">>> RANKING:");
        ranking.forEach(row ->
                System.out.printf("    %s | Participações=%s | Ouro=%s | Destaques=%s%n",
                        row[1], row[2], row[3], row[4]));
        long ids = ranking.stream().map(r -> r[0]).distinct().count();
        assertThat(ids).isEqualTo(ranking.size());
    }

    @Test
    @DisplayName("Deve gerar relatório de missões com totais corretos")
    void deveGerarRelatorioMissoes() {
        OffsetDateTime inicio = OffsetDateTime.now().minusDays(1);
        OffsetDateTime fim = OffsetDateTime.now().plusDays(1);
        List<Object[]> relatorio = participacaoRepo.findRelatorioMissoes(inicio, fim);
        assertThat(relatorio).isNotEmpty();
        System.out.println(">>> RELATÓRIO DE MISSÕES:");
        relatorio.forEach(row ->
                System.out.printf("    %s | Status=%s | Participantes=%s | Total Ouro=%s%n",
                        row[1], row[2], row[4], row[5]));
        Object[] missaoRow = relatorio.stream()
                .filter(r -> r[1].toString().equals("Destruir o Anel"))
                .findFirst().orElseThrow();
        assertThat(((Number) missaoRow[4]).longValue()).isEqualTo(2L);
        assertThat(new BigDecimal(missaoRow[5].toString()))
                .isEqualByComparingTo(new BigDecimal("700.00"));
    }
}