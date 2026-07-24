import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { api } from '../api/client';
import { getDispositivoHash } from '../utils/dispositivo';
import Carregando from '../components/Carregando';

export default function RespostaPublicaPage() {
  const { linkToken } = useParams();
  const [pesquisa, setPesquisa] = useState(null);
  const [erro, setErro] = useState(null);
  const [enviado, setEnviado] = useState(false);
  const [etapa, setEtapa] = useState(1);

  const [respostas, setRespostas] = useState({}); // perguntaId -> { opcaoRespostaId, textoLivre }

  // Etapa 1 - perfil do respondente (escopo 5.2 a 5.7 do questionario NR-1)
  const [departamentoId, setDepartamentoId] = useState('');
  const [unidadeId, setUnidadeId] = useState('');
  const [gheId, setGheId] = useState('');
  const [grupoOcupacionalId, setGrupoOcupacionalId] = useState('');
  const [tempoEmpresaId, setTempoEmpresaId] = useState('');
  const [sexoId, setSexoId] = useState('');
  const [faixaEtariaId, setFaixaEtariaId] = useState('');
  const [identificarSe, setIdentificarSe] = useState(false);
  const [nomeColaborador, setNomeColaborador] = useState('');
  const [consentimento, setConsentimento] = useState(false);

  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    api
      .get(`/api/publico/pesquisas/${linkToken}`, { auth: false })
      .then(setPesquisa)
      .catch((err) => setErro(err.message));
  }, [linkToken]);

  function setResposta(perguntaId, valor) {
    setRespostas((prev) => ({ ...prev, [perguntaId]: valor }));
  }

  function irParaEtapa2() {
    setErro(null);

    if (!unidadeId || !gheId || !grupoOcupacionalId || !tempoEmpresaId) {
      setErro('Preencha unidade, grupo de exposição (GHE), grupo ocupacional e tempo de empresa antes de continuar.');
      return;
    }
    if (!pesquisa.permiteRespostaAnonima && !nomeColaborador) {
      setErro('Esta pesquisa exige identificação antes de continuar.');
      return;
    }
    if (!consentimento) {
      setErro('É necessário aceitar o consentimento antes de continuar.');
      return;
    }

    setEtapa(2);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function voltarParaEtapa1() {
    setErro(null);
    setEtapa(1);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setErro(null);

    const itens = Object.entries(respostas).map(([perguntaId, valor]) => ({
      perguntaId: Number(perguntaId),
      opcaoRespostaId: valor.opcaoRespostaId ? Number(valor.opcaoRespostaId) : null,
      textoLivre: valor.textoLivre || null,
    }));

    if (itens.length === 0) {
      setErro('Responda pelo menos uma pergunta.');
      return;
    }

    const vaiSeIdentificar = identificarSe || !pesquisa.permiteRespostaAnonima;

    setEnviando(true);
    try {
      await api.post(
        `/api/publico/pesquisas/${linkToken}/respostas`,
        {
          nomeColaborador: vaiSeIdentificar && nomeColaborador ? nomeColaborador : null,
          departamentoId: departamentoId ? Number(departamentoId) : null,
          unidadeCodigo: unidadeId || null,
          gheCodigo: gheId || null,
          grupoOcupacionalId: grupoOcupacionalId ? Number(grupoOcupacionalId) : null,
          tempoEmpresaId: tempoEmpresaId ? Number(tempoEmpresaId) : null,
          sexoId: sexoId ? Number(sexoId) : null,
          faixaEtariaId: faixaEtariaId ? Number(faixaEtariaId) : null,
          consentimentoAceito: consentimento,
          dispositivoHash: getDispositivoHash(),
          itens,
        },
        { auth: false }
      );
      setEnviado(true);
    } catch (err) {
      setErro(err.message);
    } finally {
      setEnviando(false);
    }
  }

  if (erro && !pesquisa) return <div className="center-box"><p className="error-msg">{erro}</p></div>;
  if (!pesquisa) return <div className="center-box"><Carregando texto="Carregando formulário..." /></div>;

  if (enviado) {
    return (
      <div className="center-box">
        <div className="card">
          <h1>Obrigado!</h1>
          <p>Sua resposta foi registrada com sucesso.</p>
        </div>
      </div>
    );
  }

  const dominios = pesquisa.dominios || {};

  return (
    <div className="public-form-wrapper">
      <div className="card">
        <h1>{pesquisa.formulario.nomeFormulario}</h1>
        <p className="muted">{pesquisa.nomeCiclo}</p>
        <p className="etapa-indicador">
          {etapa === 1 ? 'Etapa 1 de 2 — Seu perfil' : 'Etapa 2 de 2 — Perguntas'}
        </p>

        {etapa === 1 && pesquisa.textoAberturaFormulario && (
          <div className="texto-abertura-formulario">
            {pesquisa.textoAberturaFormulario.split('\n').map((linha, i) => (
              linha.trim() ? <p key={i}>{linha}</p> : null
            ))}
            {(pesquisa.responsavelTecnicoNome || pesquisa.responsavelTecnicoCrp) && (
              <p className="muted">
                Psicólogo responsável: {pesquisa.responsavelTecnicoNome}
                {pesquisa.responsavelTecnicoCrp ? ` — CRP ${pesquisa.responsavelTecnicoCrp}` : ''}
              </p>
            )}
          </div>
        )}

        {etapa === 1 && (
          <div className="metodologia-info">
            <h3>Sobre a metodologia deste questionário</h3>
            <p>
              Este questionário foi desenvolvido com base em metodologias reconhecidas internacionalmente
              para avaliação de fatores psicossociais no trabalho, alinhadas à NR-01, à NR-17 e à ISO 45003.
            </p>
            <p className="muted">
              Embora não reproduza integralmente nenhum instrumento específico, sua elaboração foi
              inspirada em modelos consolidados como o COPSOQ e o COPSOQ II, o ISTAS21, o HSE Management
              Standards Indicator Tool, o Modelo Demanda-Controle-Apoio, o Modelo Esforço-Recompensa, a
              ISO 45003, o Manual de Avaliação dos Fatores de Riscos Psicossociais Relacionados ao
              Trabalho do Ministério do Trabalho e Emprego, e as Normas Regulamentadoras NR-01 e NR-17.
            </p>
          </div>
        )}

        <form onSubmit={handleSubmit}>
          {etapa === 1 && (
            <fieldset className="bloco-fieldset">
              <legend>Perfil do respondente</legend>
              <p className="muted">
                Essas informações não identificam você (a não ser que opte por se identificar
                abaixo) e são usadas apenas para segmentar os resultados da pesquisa.
              </p>

              <div className="form-grid-2col">
                {pesquisa.departamentos && pesquisa.departamentos.length > 0 && (
                  <label>
                    Seu departamento
                    <select value={departamentoId} onChange={(e) => setDepartamentoId(e.target.value)}>
                      <option value="">Prefiro não informar</option>
                      {pesquisa.departamentos.map((d) => (
                        <option key={d.id} value={d.id}>{d.nome}</option>
                      ))}
                    </select>
                  </label>
                )}

                <label>
                  Unidade *
                  <select value={unidadeId} onChange={(e) => setUnidadeId(e.target.value)} required>
                    <option value="">Selecione...</option>
                    {(dominios.unidades || []).map((o) => (
                      <option key={o.id} value={o.id}>{o.descricao}</option>
                    ))}
                  </select>
                </label>

                <label>
                  Grupo de Exposição (GHE) *
                  <select value={gheId} onChange={(e) => setGheId(e.target.value)} required>
                    <option value="">Selecione...</option>
                    {(dominios.ghe || []).map((o) => (
                      <option key={o.id} value={o.id}>{o.descricao}</option>
                    ))}
                  </select>
                </label>

                <label>
                  Grupo Ocupacional *
                  <select value={grupoOcupacionalId} onChange={(e) => setGrupoOcupacionalId(e.target.value)} required>
                    <option value="">Selecione...</option>
                    {(dominios.gruposOcupacionais || []).map((o) => (
                      <option key={o.id} value={o.id}>{o.descricao}</option>
                    ))}
                  </select>
                </label>

                <label>
                  Tempo de Empresa *
                  <select value={tempoEmpresaId} onChange={(e) => setTempoEmpresaId(e.target.value)} required>
                    <option value="">Selecione...</option>
                    {(dominios.temposEmpresa || []).map((o) => (
                      <option key={o.id} value={o.id}>{o.descricao}</option>
                    ))}
                  </select>
                </label>

                <label>
                  Sexo (opcional)
                  <select value={sexoId} onChange={(e) => setSexoId(e.target.value)}>
                    <option value="">Prefiro não informar</option>
                    {(dominios.sexos || []).map((o) => (
                      <option key={o.id} value={o.id}>{o.descricao}</option>
                    ))}
                  </select>
                </label>

                <label>
                  Faixa Etária (opcional)
                  <select value={faixaEtariaId} onChange={(e) => setFaixaEtariaId(e.target.value)}>
                    <option value="">Prefiro não informar</option>
                    {(dominios.faixasEtarias || []).map((o) => (
                      <option key={o.id} value={o.id}>{o.descricao}</option>
                    ))}
                  </select>
                </label>
              </div>

              {pesquisa.permiteRespostaAnonima ? (
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    checked={identificarSe}
                    onChange={(e) => setIdentificarSe(e.target.checked)}
                  />
                  Quero me identificar (opcional)
                </label>
              ) : (
                <p className="muted">Esta pesquisa exige identificação.</p>
              )}
              {(identificarSe || !pesquisa.permiteRespostaAnonima) && (
                <label>
                  Seu nome
                  <input
                    value={nomeColaborador}
                    onChange={(e) => setNomeColaborador(e.target.value)}
                    required={!pesquisa.permiteRespostaAnonima}
                  />
                </label>
              )}

              <label className="checkbox-label">
                <input
                  type="checkbox"
                  checked={consentimento}
                  onChange={(e) => setConsentimento(e.target.checked)}
                />
                Li e aceito que meus dados sejam usados para fins desta pesquisa organizacional (LGPD).
              </label>

              {erro && <div className="error-msg">{erro}</div>}

              <button type="button" onClick={irParaEtapa2}>Próximo</button>
            </fieldset>
          )}

          {etapa === 2 && (
            <>
              {pesquisa.formulario.blocos.map((bloco) => (
                <fieldset key={bloco.id} className="bloco-fieldset">
                  <legend>{bloco.nome}</legend>
                  {bloco.perguntas.map((pergunta) => (
                    <div key={pergunta.id} className="pergunta-item">
                      <p className="pergunta-texto">{pergunta.texto}</p>
                      {pergunta.tipo === 'TEXTO_ABERTO' ? (
                        <textarea
                          rows={3}
                          onChange={(e) => setResposta(pergunta.id, { textoLivre: e.target.value })}
                        />
                      ) : (
                        <div className="opcoes-row">
                          {pergunta.opcoes.map((opcao) => (
                            <label key={opcao.id} className="opcao-label">
                              <input
                                type="radio"
                                name={`pergunta-${pergunta.id}`}
                                value={opcao.id}
                                required={pergunta.obrigatoria}
                                onChange={(e) => setResposta(pergunta.id, { opcaoRespostaId: e.target.value })}
                              />
                              {opcao.texto}
                            </label>
                          ))}
                        </div>
                      )}
                    </div>
                  ))}
                </fieldset>
              ))}

              {erro && <div className="error-msg">{erro}</div>}

              <div className="etapa-acoes">
                <button type="button" className="btn-secundario" onClick={voltarParaEtapa1}>
                  &larr; Voltar
                </button>
                <button type="submit" disabled={enviando}>
                  {enviando ? 'Enviando...' : 'Enviar respostas'}
                </button>
              </div>
            </>
          )}
        </form>
      </div>
    </div>
  );
}
