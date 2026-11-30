import React from 'react';
import { Link } from 'react-router-dom';

function Dashboard() {
  return (
    <div className="container py-4">
      <div className="p-5 mb-4 bg-white rounded-3 shadow-sm border">
        <div className="container-fluid py-2">
          <h1 className="display-6 fw-bold text-dark">Architecture Distribuée E-Commerce</h1>
          <p className="col-md-9 fs-5 text-muted">
            Application micro-services basée sur <strong>CQRS</strong>, <strong>Event Sourcing</strong>, <strong>Axon Server</strong>, <strong>Apache Kafka</strong> et <strong>Spring Cloud</strong>.
          </p>
          <hr className="my-4" />
          <div className="d-flex gap-2">
            <Link className="btn btn-primary btn-lg" to="/orders">
              <i className="bi bi-cart3 me-2"></i>Passer une Commande
            </Link>
            <Link className="btn btn-outline-info btn-lg" to="/analytics">
              <i className="bi bi-graph-up-arrow me-2"></i>Voir Analytics Temps Réel
            </Link>
          </div>
        </div>
      </div>

      <div className="row g-4">
        <div className="col-md-3">
          <div className="card h-100 shadow-sm border-0 text-center p-3">
            <div className="card-body">
              <div className="fs-1 text-primary mb-2"><i className="bi bi-people-fill"></i></div>
              <h5 className="card-title fw-bold">Customer-Service</h5>
              <p className="card-text text-muted small">Gestion des clients avec Axon CQRS et MySQL.</p>
              <Link to="/customers" className="btn btn-sm btn-outline-primary">Gérer les clients</Link>
            </div>
          </div>
        </div>

        <div className="col-md-3">
          <div className="card h-100 shadow-sm border-0 text-center p-3">
            <div className="card-body">
              <div className="fs-1 text-warning mb-2"><i className="bi bi-box-seam-fill"></i></div>
              <h5 className="card-title fw-bold">Inventory-Service</h5>
              <p className="card-text text-muted small">Gestion des catégories, produits et états de stock.</p>
              <Link to="/products" className="btn btn-sm btn-outline-warning">Catalogue</Link>
            </div>
          </div>
        </div>

        <div className="col-md-3">
          <div className="card h-100 shadow-sm border-0 text-center p-3">
            <div className="card-body">
              <div className="fs-1 text-success mb-2"><i className="bi bi-cart-check-fill"></i></div>
              <h5 className="card-title fw-bold">Order-Service</h5>
              <p className="card-text text-muted small">Passation de commandes et publication Kafka.</p>
              <Link to="/orders" className="btn btn-sm btn-outline-success">Commandes</Link>
            </div>
          </div>
        </div>

        <div className="col-md-3">
          <div className="card h-100 shadow-sm border-0 text-center p-3">
            <div className="card-body">
              <div className="fs-1 text-info mb-2"><i className="bi bi-activity"></i></div>
              <h5 className="card-title fw-bold">Analytics-Service</h5>
              <p className="card-text text-muted small">Kafka Streams avec fenêtres glissantes de 5s.</p>
              <Link to="/analytics" className="btn btn-sm btn-outline-info">Consulter Flux</Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Dashboard;
