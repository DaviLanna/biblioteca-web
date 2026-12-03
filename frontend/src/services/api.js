import axios from 'axios';

// URL da API: em produção pode ser trocada pela variável REACT_APP_API_URL
const API_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: { 'Content-Type': 'application/json' },
});

// Usado pelo <select> de autores no LivroForm
export const autorService = {
  listar: () => api.get('/autores'),
};

export const livroService = {
  listar: () => api.get('/livros'),
  buscar: (id) => api.get(`/livros/${id}`),
  listarPorAutor: (autorId) => api.get(`/livros/autor/${autorId}`),
  criar: (livro) => api.post('/livros', livro),
  atualizar: (id, livro) => api.put(`/livros/${id}`, livro),
  deletar: (id) => api.delete(`/livros/${id}`),
};

export default api;
