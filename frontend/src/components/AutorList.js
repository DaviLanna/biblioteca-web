import React, { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { autorService } from '../services/api';

// Converte "AAAA-MM-DD" para "DD/MM/AAAA" sem problemas de fuso horário
function formatarData(data) {
  if (!data) return '-';
  const [ano, mes, dia] = data.split('-');
  return `${dia}/${mes}/${ano}`;
}

function AutorList() {
  const [autores, setAutores] = useState([]);
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(true);
  const navigate = useNavigate();

  const carregar = useCallback(() => {
    setCarregando(true);
    autorService
      .listar()
      .then((resp) => {
        setAutores(resp.data);
        setErro('');
      })
      .catch(() => setErro('Erro ao carregar autores. O backend está rodando?'))
      .finally(() => setCarregando(false));
  }, []);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const excluir = (autor) => {
    if (!window.confirm(`Excluir o autor "${autor.nome}"?`)) return;
    autorService
      .deletar(autor.id)
      .then(() => carregar())
      .catch((e) => {
        const msg = e.response?.data?.erro || 'Erro ao excluir autor.';
        setErro(msg);
      });
  };

  return (
    <div>
      <div className="cabecalho-lista">
        <h2>Autores</h2>
        <Link to="/autores/novo" className="btn btn-primario">
          + Novo Autor
        </Link>
      </div>

      {erro && <div className="erro">{erro}</div>}

      <table>
        <thead>
          <tr>
            <th>Nome</th>
            <th>Nacionalidade</th>
            <th>Data de nascimento</th>
            <th>Ações</th>
          </tr>
        </thead>
        <tbody>
          {autores.map((autor) => (
            <tr key={autor.id}>
              <td>{autor.nome}</td>
              <td>{autor.nacionalidade || '-'}</td>
              <td>{formatarData(autor.dataNascimento)}</td>
              <td className="acoes">
                <button
                  className="btn btn-editar"
                  onClick={() => navigate(`/autores/editar/${autor.id}`)}
                >
                  Editar
                </button>
                <button className="btn btn-excluir" onClick={() => excluir(autor)}>
                  Excluir
                </button>
              </td>
            </tr>
          ))}
          {!carregando && autores.length === 0 && (
            <tr>
              <td colSpan="4" className="vazio">
                Nenhum autor cadastrado.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}

export default AutorList;
