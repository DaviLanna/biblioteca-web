import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { autorService } from '../services/api';

const VAZIO = { nome: '', nacionalidade: '', dataNascimento: '' };

function AutorForm() {
  const { id } = useParams(); // existe só na rota /autores/editar/:id
  const editando = Boolean(id);
  const navigate = useNavigate();

  const [autor, setAutor] = useState(VAZIO);
  const [erro, setErro] = useState('');

  useEffect(() => {
    if (!editando) return;
    autorService
      .buscar(id)
      .then((resp) =>
        setAutor({
          nome: resp.data.nome || '',
          nacionalidade: resp.data.nacionalidade || '',
          dataNascimento: resp.data.dataNascimento || '',
        })
      )
      .catch(() => setErro('Autor não encontrado.'));
  }, [id, editando]);

  const alterar = (e) => {
    const { name, value } = e.target;
    setAutor({ ...autor, [name]: value });
  };

  const salvar = (e) => {
    e.preventDefault();
    if (!autor.nome.trim()) {
      setErro('O nome é obrigatório.');
      return;
    }
    // Campos opcionais vazios vão como null para o backend
    const dados = {
      nome: autor.nome.trim(),
      nacionalidade: autor.nacionalidade.trim() || null,
      dataNascimento: autor.dataNascimento || null,
    };
    const requisicao = editando ? autorService.atualizar(id, dados) : autorService.criar(dados);
    requisicao
      .then(() => navigate('/autores'))
      .catch(() => setErro('Erro ao salvar autor. Verifique os campos.'));
  };

  return (
    <div>
      <h2>{editando ? 'Editar Autor' : 'Novo Autor'}</h2>
      <form className="formulario" onSubmit={salvar}>
        {erro && <div className="erro">{erro}</div>}

        <div className="campo">
          <label htmlFor="nome">Nome *</label>
          <input
            id="nome"
            name="nome"
            maxLength={100}
            value={autor.nome}
            onChange={alterar}
            required
          />
        </div>

        <div className="campo">
          <label htmlFor="nacionalidade">Nacionalidade</label>
          <input
            id="nacionalidade"
            name="nacionalidade"
            maxLength={50}
            value={autor.nacionalidade}
            onChange={alterar}
          />
        </div>

        <div className="campo">
          <label htmlFor="dataNascimento">Data de nascimento</label>
          <input
            id="dataNascimento"
            name="dataNascimento"
            type="date"
            value={autor.dataNascimento}
            onChange={alterar}
          />
        </div>

        <div className="botoes-form">
          <button type="submit" className="btn btn-primario">
            Salvar
          </button>
          <button type="button" className="btn" onClick={() => navigate('/autores')}>
            Cancelar
          </button>
        </div>
      </form>
    </div>
  );
}

export default AutorForm;
