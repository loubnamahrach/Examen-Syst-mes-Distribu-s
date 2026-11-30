import React, { useState, useEffect } from 'react';
import { getProducts, getCategories, createProduct, createCategory, updateProductStock, changeProductState } from '../services/api';

function Products() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [newProd, setNewProd] = useState({ name: '', price: 0, quantity: 0, state: 'AVAILABLE', categoryId: '' });
  const [newCat, setNewCat] = useState({ name: '', description: '' });
  const [message, setMessage] = useState('');

  const loadData = () => {
    setLoading(true);
    Promise.all([getProducts(), getCategories()])
      .then(([prodRes, catRes]) => {
        setProducts(prodRes.data);
        setCategories(catRes.data);
        if (catRes.data.length > 0 && !newProd.categoryId) {
          setNewProd(p => ({ ...p, categoryId: catRes.data[0].id }));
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

  const handleCreateProduct = (e) => {
    e.preventDefault();
    createProduct(newProd).then(() => {
      setMessage('Produit ajouté avec succès !');
      setTimeout(() => { setMessage(''); loadData(); }, 1200);
    });
  };

  const handleCreateCategory = (e) => {
    e.preventDefault();
    createCategory(newCat).then(() => {
      setMessage('Catégorie ajoutée avec succès !');
      setNewCat({ name: '', description: '' });
      setTimeout(() => { setMessage(''); loadData(); }, 1200);
    });
  };

  const handleStockUpdate = (id, currentQty) => {
    const qty = prompt('Nouvelle quantité en stock :', currentQty);
    if (qty !== null && !isNaN(qty)) {
      updateProductStock(id, parseInt(qty)).then(() => {
        loadData();
      });
    }
  };

  const handleStateChange = (id, newState) => {
    changeProductState(id, newState).then(() => {
      loadData();
    });
  };

  const getBadgeClass = (state) => {
    switch (state) {
      case 'AVAILABLE': return 'bg-success';
      case 'OUT_OF_STOCK': return 'bg-danger';
      case 'PRODUCTION': return 'bg-warning text-dark';
      case 'ABANDONED': return 'bg-secondary';
      default: return 'bg-info';
    }
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2><i className="bi bi-box-seam-fill text-warning me-2"></i>Produits & Stocks</h2>
        <div>
          <button className="btn btn-outline-dark me-2" data-bs-toggle="modal" data-bs-target="#addCategoryModal">
            <i className="bi bi-tag-fill me-1"></i> Nouvelle Catégorie
          </button>
          <button className="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addProductModal">
            <i className="bi bi-plus-circle-fill me-1"></i> Nouveau Produit
          </button>
        </div>
      </div>

      {message && <div className="alert alert-success">{message}</div>}

      <div className="card shadow-sm">
        <div className="card-header bg-white fw-bold">Catalogue des Produits</div>
        <div className="card-body p-0">
          {loading ? (
            <div className="text-center p-4">Chargement...</div>
          ) : products.length === 0 ? (
            <div className="text-center p-4 text-muted">Aucun produit disponible.</div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover align-middle mb-0">
                <thead className="table-light">
                  <tr>
                    <th>Produit</th>
                    <th>Catégorie</th>
                    <th>Prix</th>
                    <th>Stock</th>
                    <th>État</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {products.map(p => (
                    <tr key={p.id}>
                      <td className="fw-semibold">{p.name}</td>
                      <td>{p.category ? p.category.name : '-'}</td>
                      <td>{p.price} DH</td>
                      <td>
                        <span className={`badge ${p.quantity === 0 ? 'bg-danger' : 'bg-primary'}`}>
                          {p.quantity} en stock
                        </span>
                      </td>
                      <td>
                        <span className={`badge ${getBadgeClass(p.state)}`}>
                          {p.state}
                        </span>
                      </td>
                      <td>
                        <button className="btn btn-sm btn-outline-primary me-2" onClick={() => handleStockUpdate(p.id, p.quantity)}>
                          <i className="bi bi-pencil-square"></i> Stock
                        </button>
                        <select className="form-select form-select-sm d-inline-block w-auto"
                                value={p.state} onChange={e => handleStateChange(p.id, e.target.value)}>
                          <option value="AVAILABLE">AVAILABLE</option>
                          <option value="OUT_OF_STOCK">OUT_OF_STOCK</option>
                          <option value="PRODUCTION">PRODUCTION</option>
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

      {/* Modal Produit */}
      <div className="modal fade" id="addProductModal" tabIndex="-1">
        <div className="modal-dialog">
          <div className="modal-content">
            <form onSubmit={handleCreateProduct}>
              <div className="modal-header">
                <h5 className="modal-title">Ajouter un Produit</h5>
                <button type="button" className="btn-close" data-bs-dismiss="modal"></button>
              </div>
              <div className="modal-body">
                <div className="mb-3">
                  <label className="form-label">Nom du produit</label>
                  <input type="text" className="form-control" required
                         value={newProd.name} onChange={e => setNewProd({...newProd, name: e.target.value})} />
                </div>
                <div className="mb-3">
                  <label className="form-label">Catégorie</label>
                  <select className="form-select" required
                          value={newProd.categoryId} onChange={e => setNewProd({...newProd, categoryId: e.target.value})}>
                    {categories.map(c => (
                      <option key={c.id} value={c.id}>{c.name}</option>
                    ))}
                  </select>
                </div>
                <div className="row mb-3">
                  <div className="col">
                    <label className="form-label">Prix (DH)</label>
                    <input type="number" step="0.01" className="form-control" required
                           value={newProd.price} onChange={e => setNewProd({...newProd, price: parseFloat(e.target.value)})} />
                  </div>
                  <div className="col">
                    <label className="form-label">Quantité</label>
                    <input type="number" className="form-control" required
                           value={newProd.quantity} onChange={e => setNewProd({...newProd, quantity: parseInt(e.target.value)})} />
                  </div>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">Annuler</button>
                <button type="submit" className="btn btn-primary" data-bs-dismiss="modal">Créer</button>
              </div>
            </form>
          </div>
        </div>
      </div>

      {/* Modal Catégorie */}
      <div className="modal fade" id="addCategoryModal" tabIndex="-1">
        <div className="modal-dialog">
          <div className="modal-content">
            <form onSubmit={handleCreateCategory}>
              <div className="modal-header">
                <h5 className="modal-title">Ajouter une Catégorie</h5>
                <button type="button" className="btn-close" data-bs-dismiss="modal"></button>
              </div>
              <div className="modal-body">
                <div className="mb-3">
                  <label className="form-label">Nom de la catégorie</label>
                  <input type="text" className="form-control" required
                         value={newCat.name} onChange={e => setNewCat({...newCat, name: e.target.value})} />
                </div>
                <div className="mb-3">
                  <label className="form-label">Description</label>
                  <textarea className="form-control" rows="2"
                         value={newCat.description} onChange={e => setNewCat({...newCat, description: e.target.value})}></textarea>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">Annuler</button>
                <button type="submit" className="btn btn-dark" data-bs-dismiss="modal">Enregistrer</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Products;
