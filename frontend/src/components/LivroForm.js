import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { autorService, livroService } from '../services/api';

const VAZIO = { titulo: '', isbn: '', anoPublicacao: '', genero: '', autorId: '' };

function LivroForm() {
  const { id } = useParams(); // existe só na rota /livros/editar/:id
  const editando = Boolean(id);
  const navigate = useNavigate();

  const [livro, setLivro] = useState(VAZIO);
  const [autores, setAutores] = useState([]);
  const [erro, setErro] = useState('');

  // Carrega os autores para o <select>
  useEffect(() => {
    autorService
      .listar()
      .then((resp) => setAutores(resp.data))
      .catch(() => setErro('Erro ao carregar autores.'));
  }, []);

  // No modo edição, carrega o livro
  useEffect(() => {
    if (!editando) return;
    livroService
      .buscar(id)
      .then((resp) => {
        const l = resp.data;
        setLivro({
          titulo: l.titulo || '',
          isbn: l.isbn || '',
          anoPublicacao: l.anoPublicacao ?? '',
          genero: l.genero || '',
          autorId: l.autor ? String(l.autor.id) : '',
        });
      })
      .catch(() => setErro('Livro não encontrado.'));
  }, [id, editando]);

  const alterar = (e) => {
    const { name, value } = e.target;
    setLivro({ ...livro, [name]: value });
  };

  const salvar = (e) => {
    e.preventDefault();
    if (!livro.titulo.trim()) {
      setErro('O título é obrigatório.');
      return;
    }
    if (!livro.autorId) {
      setErro('Selecione o autor.');
      return;
    }
    // O autor vai só com o id: "autor": { "id": 1 }
    const dados = {
      titulo: livro.titulo.trim(),
      isbn: livro.isbn.trim() || null,
      anoPublicacao: livro.anoPublicacao === '' ? null : Number(livro.anoPublicacao),
      genero: livro.genero.trim() || null,
      autor: { id: Number(livro.autorId) },
    };
    const requisicao = editando ? livroService.atualizar(id, dados) : livroService.criar(dados);
    requisicao
      .then(() => navigate('/livros'))
      .catch(() => setErro('Erro ao salvar livro. Verifique os campos.'));
  };

  return (
    <div>
      <h2>{editando ? 'Editar Livro' : 'Novo Livro'}</h2>
      <form className="formulario" onSubmit={salvar}>
        {erro && <div className="erro">{erro}</div>}

        <div className="campo">
          <label htmlFor="titulo">Título *</label>
          <input
            id="titulo"
            name="titulo"
            maxLength={200}
            value={livro.titulo}
            onChange={alterar}
            required
          />
        </div>

        <div className="campo">
          <label htmlFor="autorId">Autor *</label>
          <select id="autorId" name="autorId" value={livro.autorId} onChange={alterar} required>
            <option value="">Selecione um autor...</option>
            {autores.map((autor) => (
              <option key={autor.id} value={autor.id}>
                {autor.nome}
              </option>
            ))}
          </select>
          {autores.length === 0 && (
            <small>
              Nenhum autor cadastrado. <Link to="/autores/novo">Cadastre um autor</Link> primeiro.
            </small>
          )}
        </div>

        <div className="campo">
          <label htmlFor="isbn">ISBN</label>
          <input id="isbn" name="isbn" maxLength={20} value={livro.isbn} onChange={alterar} />
        </div>

        <div className="campo">
          <label htmlFor="anoPublicacao">Ano de publicação</label>
          <input
            id="anoPublicacao"
            name="anoPublicacao"
            type="number"
            value={livro.anoPublicacao}
            onChange={alterar}
          />
        </div>

        <div className="campo">
          <label htmlFor="genero">Gênero</label>
          <input id="genero" name="genero" maxLength={50} value={livro.genero} onChange={alterar} />
        </div>

        <div className="botoes-form">
          <button type="submit" className="btn btn-primario">
            Salvar
          </button>
          <button type="button" className="btn" onClick={() => navigate('/livros')}>
            Cancelar
          </button>
        </div>
      </form>
    </div>
  );
}

export default LivroForm;
