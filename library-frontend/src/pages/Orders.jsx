import { useState, useEffect } from 'react';
import { orderApi } from '../services/api';
import { useAuth } from '../providers/AuthProvider';
import { ShoppingBag, ArrowRight } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const Orders = () => {
  const { isAuthenticated, login } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    if (!isAuthenticated) return;

    const fetchOrders = async () => {
      try {
        const response = await orderApi.get('/api/orders/my-orders');
        setOrders(response.data || []);
      } catch (err) {
        console.error("Failed to fetch orders:", err);
        setError("Failed to load your purchase history.");
      } finally {
        setLoading(false);
      }
    };

    fetchOrders();
  }, [isAuthenticated]);

  const handlePayRetry = async (orderId) => {
    try {
      const payResponse = await orderApi.post(`/api/orders/${orderId}/pay`);
      
      if (payResponse.data && payResponse.data.payment_url) {
        window.location.href = payResponse.data.payment_url;
      } else if (payResponse.request?.responseURL && payResponse.request.responseURL !== payResponse.config.url) {
        window.location.href = payResponse.request.responseURL;
      } else {
        alert("Couldn't retrieve payment URL. Please try again later.");
      }
    } catch (err) {
      console.error("Payment retry failed:", err);
      alert("Failed to initiate payment. Please try again later.");
    }
  };

  if (!isAuthenticated) {
    return (
      <div className="container" style={{ padding: '4rem 0', textAlign: 'center' }}>
        <h2>Please login to view your purchase history.</h2>
        <button className="btn" onClick={login} style={{ marginTop: '1rem' }}>Login</button>
      </div>
    );
  }

  if (loading) {
    return (
      <div className="container" style={{ padding: '4rem 0', display: 'flex', justifyContent: 'center' }}>
        <div className="loader"></div>
      </div>
    );
  }

  return (
    <div className="container" style={{ padding: '4rem 0' }}>
      <h1 style={{ marginBottom: '2rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
        <ShoppingBag size={28} />
        Purchase History
      </h1>

      {error && <div className="error-message">{error}</div>}

      {orders.length === 0 && !error ? (
        <div style={{ textAlign: 'center', padding: '3rem', background: 'var(--card-bg)', borderRadius: 'var(--radius)' }}>
          <ShoppingBag size={48} style={{ opacity: 0.5, marginBottom: '1rem' }} />
          <h3>No orders found</h3>
          <p style={{ color: 'var(--text-secondary)' }}>You haven't made any purchases yet.</p>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          {orders.map(order => (
            <div key={order.id} className="card" style={{ padding: '1.5rem' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', borderBottom: '1px solid var(--border-color)', paddingBottom: '1rem', marginBottom: '1rem' }}>
                <div>
                  <h3 style={{ margin: 0 }}>Order #{order.id}</h3>
                  <span style={{ 
                    display: 'inline-block', 
                    marginTop: '0.5rem',
                    padding: '0.25rem 0.75rem', 
                    borderRadius: '1rem',
                    fontSize: '0.85rem',
                    fontWeight: 'bold',
                    backgroundColor: order.status?.toUpperCase() === 'SUCCESS' ? 'rgba(34, 197, 94, 0.2)' : 
                                     order.status?.toUpperCase() === 'CREATED' ? 'rgba(234, 179, 8, 0.2)' : 
                                     order.status?.toUpperCase() === 'FAILED' ? 'rgba(239, 68, 68, 0.2)' : 'var(--bg-color)',
                    color: order.status?.toUpperCase() === 'SUCCESS' ? '#22c55e' : 
                           order.status?.toUpperCase() === 'CREATED' ? '#eab308' : 
                           order.status?.toUpperCase() === 'FAILED' ? '#ef4444' : 'var(--text-color)'
                  }}>
                    {order.status}
                  </span>
                </div>
                <div style={{ textAlign: 'right' }}>
                  <div style={{ fontSize: '1.25rem', fontWeight: 'bold' }}>${order.amount}</div>
                  {order.status?.toUpperCase() === 'CREATED' && (
                     <button 
                       className="btn" 
                       style={{ marginTop: '0.5rem', padding: '0.5rem 1rem', fontSize: '0.9rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}
                       onClick={() => handlePayRetry(order.id)}
                     >
                       Pay Now <ArrowRight size={16} />
                     </button>
                  )}
                </div>
              </div>
              
              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: '1rem' }}>
                {order.items?.map(item => (
                  <div key={item.id} style={{ display: 'flex', gap: '1rem', alignItems: 'center', background: 'var(--bg-color)', padding: '0.75rem', borderRadius: 'var(--radius)' }}>
                    <div style={{ flex: 1 }}>
                      <p style={{ margin: 0, fontWeight: '500', fontSize: '0.9rem' }}>{item.name}</p>
                      <p style={{ margin: 0, color: 'var(--text-secondary)', fontSize: '0.8rem' }}>${item.price}</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default Orders;
