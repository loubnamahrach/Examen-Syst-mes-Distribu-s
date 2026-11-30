import React, { useState, useEffect } from 'react';
import { getCustomers, createCustomer } from '../services/api';

function Customers() {
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [formData, setFormData] = useState({ name: '', address: '', email: '', phone: '' });
  const [message, setMessage] = useState('');

  const fetchCustomers = () => {
    setLoading(true);
    getCustomers()
      .then(res => {
        setCustomers(res.data);
        setLoading(false);
      })
      .catch(err => {
        console.error(err);
        setLoading(false);
      });
  };

  useEffect(() => {
    fetchCustomers();
  }, []);

  const handleSubmit = (e) => {
    e.preventDefault();
    createCustomer(formData)
      .then(() => {
        setMessage('Client créé avec succès (CQRS Command exécutée) !');
        setFormData({ name: '', address: '', email: '', phone: '' });
        setTimeout(() => {
          setMessage('');
          fetchCustomers();
        }, 1200);
      })
      .catch(err => {
        setMessage('Erreur lors de la création du client.');
        console.error(err);
      });
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2><i className="bi bi-people-fill text-primary me-2"></i>Gestion des Clients</h2>
        <button className="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addCustomerModal">
          <i className="bi bi-person-plus-fill me-1"></i> Nouveau Client
        </button>
      </div>

      {message && <div className="alert alert-info alert-dismissible">{message}</div>}

      <div className="card shadow-sm">
        <div className="card-header bg-white fw-bold">Liste des clients enregistrés</div>
        <div className="card-body p-0">
          {loading ? (
            <div className="text-center p-4">Chargement...</div>
          ) : customers.length === 0 ? (
            <div className="text-center p-4 text-muted">Aucun client trouvé.</div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover align-middle mb-0">
                <thead className="table-light">
                  <tr>
                    <th>ID</th>
                    <th>Nom</th>
                    <th>Email</th>
                    <th>Téléphone</th>
                    <th>Adresse</th>
                  </tr>
                </thead>
                <tbody>
                  {customers.map(c => (
                    <tr key={c.id}>
                      <td><code className="text-primary">{c.id}</code></td>
                      <td className="fw-semibold">{c.name}</td>
                      <td>{c.email}</td>
                      <td>{c.phone}</td>
                      <td>{c.address}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Modal Ajout */}
      <div className="modal fade" id="addCustomerModal" tabIndex="-1">
        <div className="modal-dialog">
          <div className="modal-content">
            <form onSubmit={handleSubmit}>
              <div className="modal-header">
                <h5 className="modal-title">Ajouter un Client</h5>
                <button type="button" className="btn-close" data-bs-dismiss="modal"></button>
              </div>
              <div className="modal-body">
                <div className="mb-3">
                  <label className="form-label">Nom complet</label>
                  <input type="text" className="form-control" required
                         value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})} />
                </div>
                <div className="mb-3">
                  <label className="form-label">Email</label>
                  <input type="email" className="form-control" required
                         value={formData.email} onChange={e => setFormData({...formData, email: e.target.value})} />
                </div>
                <div className="mb-3">
                  <label className="form-label">Téléphone</label>
                  <input type="text" className="form-control" required
                         value={formData.phone} onChange={e => setFormData({...formData, phone: e.target.value})} />
                </div>
                <div className="mb-3">
                  <label className="form-label">Adresse</label>
                  <textarea className="form-control" required rows="2"
                         value={formData.address} onChange={e => setFormData({...formData, address: e.target.value})}></textarea>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">Annuler</button>
                <button type="submit" className="btn btn-primary" data-bs-dismiss="modal">Enregistrer</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Customers;
