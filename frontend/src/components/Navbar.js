import React from 'react';
import { Link, useLocation } from 'react-router-dom';

function Navbar() {
  const location = useLocation();

  const isActive = (path) => location.pathname === path ? 'active fw-bold' : '';

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
      <div className="container">
        <Link className="navbar-brand fw-bold" to="/">
          <i className="bi bi-diagram-3-fill text-warning me-2"></i>
          Distributed E-Commerce
        </Link>
        <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span className="navbar-toggler-icon"></span>
        </button>
        <div className="collapse navbar-collapse" id="navbarNav">
          <ul className="navbar-nav me-auto">
            <li className="nav-item">
              <Link className={`nav-link ${isActive('/')}`} to="/">
                <i className="bi bi-speedometer2 me-1"></i> Dashboard
              </Link>
            </li>
            <li className="nav-item">
              <Link className={`nav-link ${isActive('/customers')}`} to="/customers">
                <i className="bi bi-people-fill me-1"></i> Clients
              </Link>
            </li>
            <li className="nav-item">
              <Link className={`nav-link ${isActive('/products')}`} to="/products">
                <i className="bi bi-box-seam-fill me-1"></i> Produits & Stocks
              </Link>
            </li>
            <li className="nav-item">
              <Link className={`nav-link ${isActive('/orders')}`} to="/orders">
                <i className="bi bi-cart-check-fill me-1"></i> Commandes
              </Link>
            </li>
            <li className="nav-item">
              <Link className={`nav-link ${isActive('/analytics')}`} to="/analytics">
                <i className="bi bi-graph-up-arrow text-info me-1"></i> Analytics (Kafka Streams)
              </Link>
            </li>
          </ul>
          <span className="badge bg-secondary">
            <i className="bi bi-hdd-network me-1"></i> Gateway :8888
          </span>
        </div>
      </div>
    </nav>
  );
}

export default Navbar;
