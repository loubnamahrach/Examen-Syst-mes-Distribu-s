import React, { useState, useEffect } from 'react';

function Analytics() {
  const [metrics, setMetrics] = useState({
    timestamp: new Date().toISOString(),
    orderCount: 0,
    totalAmount: 0.0,
    averageAmount: 0.0,
    windowDuration: '5 secondes'
  });
  const [history, setHistory] = useState([]);
  const [isConnected, setIsConnected] = useState(false);

  useEffect(() => {
    // Connexion au flux SSE du microservice Analytics via la Gateway
    const eventSource = new EventSource('http://localhost:8888/analytics/stream');

    eventSource.onopen = () => {
      setIsConnected(true);
    };

    eventSource.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data);
        setMetrics(data);
        setHistory((prev) => [
          { time: new Date().toLocaleTimeString(), count: data.orderCount, total: data.totalAmount },
          ...prev.slice(0, 9)
        ]);
      } catch (err) {
        console.error('Erreur parsing SSE :', err);
      }
    };

    eventSource.onerror = () => {
      setIsConnected(false);
      eventSource.close();
    };

    return () => {
      eventSource.close();
    };
  }, []);

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2><i className="bi bi-graph-up-arrow text-info me-2"></i>Real-time Data Analytics</h2>
          <p className="text-muted mb-0">Traitement de flux en temps réel avec <strong>Apache Kafka Streams</strong></p>
        </div>
        <span className={`badge ${isConnected ? 'bg-success' : 'bg-warning text-dark'} p-2`}>
          <i className="bi bi-circle-fill me-1"></i> {isConnected ? 'Flux SSE Actif' : 'En attente du Broker Kafka'}
        </span>
      </div>

      <div className="row g-4 mb-4">
        <div className="col-md-4">
          <div className="card shadow-sm border-0 border-start border-primary border-4 bg-white p-3">
            <div className="d-flex justify-content-between align-items-center">
              <div>
                <div className="text-muted small fw-semibold">COMMANDES (FENÊTRE 5S)</div>
                <div className="fs-2 fw-bold text-primary">{metrics.orderCount}</div>
              </div>
              <div className="bg-primary-subtle text-primary p-3 rounded-circle fs-3">
                <i className="bi bi-cart3"></i>
              </div>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card shadow-sm border-0 border-start border-success border-4 bg-white p-3">
            <div className="d-flex justify-content-between align-items-center">
              <div>
                <div className="text-muted small fw-semibold">TOTAL REVENUS (FENÊTRE 5S)</div>
                <div className="fs-2 fw-bold text-success">{metrics.totalAmount.toFixed(2)} DH</div>
              </div>
              <div className="bg-success-subtle text-success p-3 rounded-circle fs-3">
                <i className="bi bi-cash-stack"></i>
              </div>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card shadow-sm border-0 border-start border-info border-4 bg-white p-3">
            <div className="d-flex justify-content-between align-items-center">
              <div>
                <div className="text-muted small fw-semibold">PANIER MOYEN</div>
                <div className="fs-2 fw-bold text-info">{metrics.averageAmount.toFixed(2)} DH</div>
              </div>
              <div className="bg-info-subtle text-info p-3 rounded-circle fs-3">
                <i className="bi bi-calculator"></i>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="card shadow-sm mb-4">
        <div className="card-header bg-white fw-bold">
          <i className="bi bi-clock-history me-2"></i>Historique des fenêtres glissantes (5 secondes)
        </div>
        <div className="card-body p-0">
          <div className="table-responsive">
            <table className="table table-hover align-middle mb-0 text-center">
              <thead className="table-light">
                <tr>
                  <th>Heure de capture</th>
                  <th>Durée de fenêtre</th>
                  <th>Nombre de commandes</th>
                  <th>Total généré (DH)</th>
                </tr>
              </thead>
              <tbody>
                {history.length === 0 ? (
                  <tr>
                    <td colSpan="4" className="p-4 text-muted">En attente de messages dans le topic Kafka...</td>
                  </tr>
                ) : (
                  history.map((h, i) => (
                    <tr key={i}>
                      <td><code>{h.time}</code></td>
                      <td><span className="badge bg-secondary">5 secondes</span></td>
                      <td className="fw-bold">{h.count}</td>
                      <td className="text-success fw-bold">{h.total.toFixed(2)} DH</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Analytics;
