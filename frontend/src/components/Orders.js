import React, { useState, useEffect } from 'react';
import { getOrders, getCustomers, getProducts, createOrder, updateOrderStatus } from '../services/api';

function Orders() {
  const [orders, setOrders] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');

  // Formulaire nouvelle commande
  const [customerId, setCustomerId] = useState('');
  const [deliveryAddress, setDeliveryAddress] = useState('');
  const [deliveryDate, setDeliveryDate] = useState('');
  const [items, setItems] = useState([{ productId: '', quantity: 1, unitPrice: 0, discount: 0 }]);

  const loadData = () => {
    setLoading(true);
    Promise.all([getOrders(), getCustomers(), getProducts()])
      .then(([ordRes, custRes, prodRes]) => {
        setOrders(ordRes.data);
        setCustomers(custRes.data);
        setProducts(prodRes.data);
        if (custRes.data.length > 0 && !customerId) {
          setCustomerId(custRes.data[0].id);
        }
        if (prodRes.data.length > 0 && items[0].productId === '') {
          setItems([{ productId: prodRes.data[0].id, quantity: 1, unitPrice: prodRes.data[0].price, discount: 0 }]);
        }
        setLoading(false);
      })
      .catch(err => {
        console.error(err);
        setLoading(false);
      });
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleAddItem = () => {
    const defaultProd = products.length > 0 ? products[0] : null;
    setItems([
      ...items,
      { productId: defaultProd ? defaultProd.id : '', quantity: 1, unitPrice: defaultProd ? defaultProd.price : 0, discount: 0 }
    ]);
  };

  const handleRemoveItem = (index) => {
    setItems(items.filter((_, i) => i !== index));
  };

  const handleItemChange = (index, field, value) => {
    const updated = [...items];
    updated[index][field] = value;
    if (field === 'productId') {
      const prod = products.find(p => p.id === value);
      if (prod) {
        updated[index].unitPrice = prod.price;
      }
    }
    setItems(updated);
  };

  const handleCreateOrder = (e) => {
    e.preventDefault();
    const payload = {
      customerId,
      deliveryAddress,
      deliveryDate: deliveryDate ? new Date(deliveryDate).toISOString() : new Date().toISOString(),
      items: items.map(item => ({
        ...item,
        quantity: parseInt(item.quantity),
        unitPrice: parseFloat(item.unitPrice),
        discount: parseFloat(item.discount)
      }))
    };

    createOrder(payload)
      .then(() => {
        setMessage('Commande créée avec succès et transmise à Kafka !');
        setTimeout(() => {
          setMessage('');
          loadData();
        }, 1200);
      })
      .catch(err => console.error(err));
  };

  const handleStatusChange = (id, newStatus) => {
    updateOrderStatus(id, newStatus).then(() => {
      loadData();
    });
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'CREATED': return 'bg-primary';
      case 'ACTIVATED': return 'bg-info text-dark';
      case 'PREPARING': return 'bg-warning text-dark';
      case 'SHIPPED': return 'bg-secondary';
      case 'DELIVERED': return 'bg-success';
      case 'ABANDONED': return 'bg-danger';
      default: return 'bg-dark';
    }
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2><i className="bi bi-cart-check-fill text-success me-2"></i>Gestion des Commandes</h2>
        <button className="btn btn-success" data-bs-toggle="modal" data-bs-target="#createOrderModal">
          <i className="bi bi-plus-lg me-1"></i> Passer une Commande
        </button>
      </div>

      {message && <div className="alert alert-success">{message}</div>}

      <div className="card shadow-sm">
        <div className="card-header bg-white fw-bold">Historique des commandes</div>
        <div className="card-body p-0">
          {loading ? (
            <div className="text-center p-4">Chargement...</div>
          ) : orders.length === 0 ? (
            <div className="text-center p-4 text-muted">Aucune commande enregistrée.</div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover align-middle mb-0">
                <thead className="table-light">
                  <tr>
                    <th>Commande ID</th>
                    <th>Client</th>
                    <th>Date</th>
                    <th>Statut</th>
                    <th>Lignes (Produits / Qté / Prix)</th>
                    <th>Changer Statut</th>
                  </tr>
                </thead>
                <tbody>
                  {orders.map(o => (
                    <tr key={o.id}>
                      <td><code className="text-success">{o.id.substring(0, 8)}...</code></td>
                      <td><span className="badge bg-light text-dark border">{o.customerId}</span></td>
                      <td>{o.orderDate ? new Date(o.orderDate).toLocaleDateString() : '-'}</td>
                      <td>
                        <span className={`badge ${getStatusBadge(o.status)}`}>{o.status}</span>
                      </td>
                      <td>
                        <ul className="list-unstyled mb-0 small">
                          {o.orderItems && o.orderItems.map((item, idx) => (
                            <li key={idx}>
                              • Prod <code>{item.productId.substring(0, 6)}</code> : {item.quantity} × {item.unitPrice} DH (-{item.discount}%)
                            </li>
                          ))}
                        </ul>
                      </td>
                      <td>
                        <select className="form-select form-select-sm w-auto"
                                value={o.status} onChange={e => handleStatusChange(o.id, e.target.value)}>
                          <option value="CREATED">CREATED</option>
                          <option value="ACTIVATED">ACTIVATED</option>
                          <option value="PREPARING">PREPARING</option>
                          <option value="SHIPPED">SHIPPED</option>
                          <option value="DELIVERED">DELIVERED</option>
                          <option value="ABANDONED">ABANDONED</option>
                        </select>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Modal Commande */}
      <div className="modal fade" id="createOrderModal" tabIndex="-1">
        <div className="modal-dialog modal-lg">
          <div className="modal-content">
            <form onSubmit={handleCreateOrder}>
              <div className="modal-header">
                <h5 className="modal-title">Créer une nouvelle commande</h5>
                <button type="button" className="btn-close" data-bs-dismiss="modal"></button>
              </div>
              <div className="modal-body">
                <div className="row mb-3">
                  <div className="col-md-6">
                    <label className="form-label">Client</label>
                    <select className="form-select" required
                            value={customerId} onChange={e => setCustomerId(e.target.value)}>
                      {customers.map(c => (
                        <option key={c.id} value={c.id}>{c.name} ({c.email})</option>
                      ))}
                    </select>
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">Date de livraison prévue</label>
                    <input type="date" className="form-control" required
                           value={deliveryDate} onChange={e => setDeliveryDate(e.target.value)} />
                  </div>
                </div>

                <div className="mb-3">
                  <label className="form-label">Adresse de livraison</label>
                  <input type="text" className="form-control" required
                         value={deliveryAddress} onChange={e => setDeliveryAddress(e.target.value)} />
                </div>

                <h6 className="fw-bold mt-4 mb-2">Lignes de commande</h6>
                {items.map((it, idx) => (
                  <div key={idx} className="row g-2 align-items-center mb-2 p-2 border rounded bg-light">
                    <div className="col-md-4">
                      <label className="small text-muted">Produit</label>
                      <select className="form-select form-select-sm"
                              value={it.productId} onChange={e => handleItemChange(idx, 'productId', e.target.value)}>
                        {products.map(p => (
                          <option key={p.id} value={p.id}>{p.name} ({p.price} DH)</option>
                        ))}
                      </select>
                    </div>
                    <div className="col-md-2">
                      <label className="small text-muted">Quantité</label>
                      <input type="number" min="1" className="form-control form-control-sm"
                             value={it.quantity} onChange={e => handleItemChange(idx, 'quantity', e.target.value)} />
                    </div>
                    <div className="col-md-3">
                      <label className="small text-muted">Prix Unitaire (DH)</label>
                      <input type="number" step="0.01" className="form-control form-control-sm"
                             value={it.unitPrice} onChange={e => handleItemChange(idx, 'unitPrice', e.target.value)} />
                    </div>
                    <div className="col-md-2">
                      <label className="small text-muted">Remise (%)</label>
                      <input type="number" min="0" max="100" className="form-control form-control-sm"
                             value={it.discount} onChange={e => handleItemChange(idx, 'discount', e.target.value)} />
                    </div>
                    <div className="col-md-1 text-end pt-3">
                      {items.length > 1 && (
                        <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => handleRemoveItem(idx)}>
                          <i className="bi bi-trash"></i>
                        </button>
                      )}
                    </div>
                  </div>
                ))}
                <button type="button" className="btn btn-sm btn-outline-secondary mt-2" onClick={handleAddItem}>
                  <i className="bi bi-plus-circle me-1"></i> Ajouter une ligne
                </button>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">Annuler</button>
                <button type="submit" className="btn btn-success" data-bs-dismiss="modal">Valider la Commande</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Orders;
