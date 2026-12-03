import React from 'react';
import { Link, NavLink, Route, Routes } from 'react-router-dom';
import AutorList from './components/AutorList';
import AutorForm from './components/AutorForm';
import './App.css';

function Home() {
  return (
    <div className="home">
      <h2>Bem-vindo à Biblioteca Web</h2>
      <p>Cadastro de autores e livros.</p>
      <Link to="/autores" className="btn btn-primario">
        Ver autores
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
          <NavLink to="/autores">Autores</NavLink>
        </nav>
      </header>
      <main className="conteudo">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/autores" element={<AutorList />} />
          <Route path="/autores/novo" element={<AutorForm />} />
          <Route path="/autores/editar/:id" element={<AutorForm />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
