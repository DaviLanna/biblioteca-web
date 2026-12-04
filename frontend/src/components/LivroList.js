import React, { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { livroService } from '../services/api';

function LivroList() {
  const [livros, setLivros] = useState([]);
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(true);
  const navigate = useNavigate();

  const carregar = useCallback(() => {
    setCarregando(true);
    livroService
      .listar()
      .then((resp) => {
        setLivros(resp.data);
        setErro('');
      })
      .catch(() => setErro('Erro ao carregar livros. O backend está rodando?'))
      .finally(() => setCarregando(false));
  }, []);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const excluir = (livro) => {
    if (!window.confirm(`Excluir o livro "${livro.titulo}"?`)) return;
    livroService
      .deletar(livro.id)
      .then(() => carregar())
      .catch(() => setErro('Erro ao excluir livro.'));
  };

  return (
    <div>
      <div className="cabecalho-lista">
        <h2>Livros</h2>
        <Link to="/livros/novo" className="btn btn-primario">
          + Novo Livro
        </Link>
      </div>

      {erro && <div className="erro">{erro}</div>}

      <table>
        <thead>
          <tr>
            <th>Título</th>
            <th>Autor</th>
            <th>ISBN</th>
            <th>Ano</th>
            <th>Gênero</th>
            <th>Ações</th>
          </tr>
        </thead>
        <tbody>
          {livros.map((livro) => (
            <tr key={livro.id}>
              <td>{livro.titulo}</td>
              <td>{livro.autor ? livro.autor.nome : '-'}</td>
              <td>{livro.isbn || '-'}</td>
              <td>{livro.anoPublicacao ?? '-'}</td>
              <td>{livro.genero || '-'}</td>
              <td className="acoes">
                <button
                  className="btn btn-editar"
                  onClick={() => navigate(`/livros/editar/${livro.id}`)}
                >
                  Editar
                </button>
                <button className="btn btn-excluir" onClick={() => excluir(livro)}>
                  Excluir
                </button>
              </td>
            </tr>
          ))}
          {!carregando && livros.length === 0 && (
            <tr>
              <td colSpan="6" className="vazio">
                Nenhum livro cadastrado.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}

export default LivroList;
