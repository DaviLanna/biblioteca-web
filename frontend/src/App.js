import React from 'react';
import { Link, NavLink, Route, Routes } from 'react-router-dom';
import LivroList from './components/LivroList';
import LivroForm from './components/LivroForm';
import './App.css';

function Home() {
  return (
    <div className="home">
      <h2>Bem-vindo à Biblioteca Web</h2>
      <p>Cadastro de autores e livros.</p>
      <Link to="/livros" className="btn btn-primario">
        Ver livros
      </Link>
    </div>
  );
}

function App() {
  return (
    <div className="app">
      <header className="topo">
        <h1>
          <Link to="/">Biblioteca Web</Link>
        </h1>
        <nav className="menu">
          <NavLink to="/livros">Livros</NavLink>
        </nav>
      </header>
      <main className="conteudo">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/livros" element={<LivroList />} />
          <Route path="/livros/novo" element={<LivroForm />} />
          <Route path="/livros/editar/:id" element={<LivroForm />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
