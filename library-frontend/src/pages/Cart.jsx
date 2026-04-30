import { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import api, { orderApi } from '../services/api';
import { useCart } from '../providers/CartProvider';
import { useAuth } from '../providers/AuthProvider';
import { Trash2, ShoppingCart, ArrowRight } from 'lucide-react';

const Cart = () => {
  const { cart, removeFromCart, clearCart } = useCart();
  const { isAuthenticated, login } = useAuth();
  const navigate = useNavigate();
  
  const [totalAmount, setTotalAmount] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Fetch updated total from server every time cart changes
  useEffect(() => {
    const fetchTotal = async () => {
      if (cart.length === 0) {
        setTotalAmount(0);
        return;
      }
      try {
        const ids = cart.map(item => item.id);
        const response = await api.post('/api/books/getAmount', ids);
        setTotalAmount(response.data);
      } catch (err) {
        console.error("Failed to verify total amount:", err);
      }
    };

    fetchTotal();
  }, [cart]);

  const handleCheckout = async () => {
    if (!isAuthenticated) {
      login();
      return;
    }

    if (cart.length === 0) return;

    setLoading(true);
    setError(null);

    try {
      const items = cart.map(item => ({
        id: item.id,
        name: item.name,
        price: item.price
      }));

      // 1. Create order
      const createResponse = await orderApi.post('/api/orders', items);
      const orderId = createResponse.data?.order_id;

      if (!orderId) {
         throw new Error("Failed to get order ID from server");
      }
      
      // Order created successfully, remove items from cart so we don't recreate the same order
      clearCart();

      // 2. Initiate payment
      // In the backend, this endpoint returns a 303 SEE_OTHER redirect.
      // Axios typically attempts to follow 3xx redirects automatically.
      const payResponse = await orderApi.post(`/api/orders/${orderId}/pay`);

      // First check if the mock proxy or backend intercepted the redirect and sent JSON
      if (payResponse.data && payResponse.data.payment_url) {
        window.location.href = payResponse.data.payment_url;
      } else if (payResponse.request && payResponse.request.responseURL && payResponse.request.responseURL !== payResponse.config.url) {
        // If Axios really followed an external redirect that is different from the original url
        window.location.href = payResponse.request.responseURL;
      } else {
         // Fallback if successful but no URL provided easily
         alert("Order created successfully, but couldn't redirect to payment gate.");
         navigate('/app/my-books');
      }

    } catch (err) {
      console.error("Checkout failed:", err);
      // Handing opaque redirect failure (CORS due to 303 pointing to external gateway)
      if (err.message === 'Network Error') {
         setError("Checkout redirect blocked by browser (CORS). Please ensure the backend returns the payment URL in the JSON response rather than a 303 redirect when called from an SPA.");
      } else if (err.response?.status === 409 && err.response?.data?.error === 'DUPLICATE_ACTIVE_ORDER') {
        setError(
          <span>
            {err.response.data.message || "You already have an active order with these books."}{" "}
            Please check your <Link to="/app/orders" style={{textDecoration: 'underline', color: 'var(--accent-color)', fontWeight: 'bold'}}>Purchase History</Link> to view or complete your created order.
          </span>
        );
      } else {
        setError("An error occurred during checkout. " + (err.response?.data?.message || err.message || ""));
      }
    } finally {
      setLoading(false);
    }
  };

  if (cart.length === 0) {
    return (
      <div className="container" style={{ padding: '4rem 0', textAlign: 'center' }}>
        <ShoppingCart size={64} style={{ margin: '0 auto', color: 'var(--text-secondary)', opacity: 0.5, marginBottom: '2rem' }} />
        <h1>Your Cart is Empty</h1>
        <p style={{ color: 'var(--text-secondary)', marginTop: '1rem', marginBottom: '2rem' }}>
          Looks like you haven't added any books to your cart yet.
        </p>
        <Link to="/app/" className="btn">
          Browse Books
        </Link>
      </div>
    );
  }

  return (
    <div className="container" style={{ padding: '4rem 0' }}>
      <h1 style={{ marginBottom: '2rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
        <ShoppingCart size={28} />
        Your Cart
      </h1>

      {error && <div className="error-message">{error}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 350px', gap: '2rem', alignItems: 'start' }}>
        {/* Cart Items List */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {cart.map((item) => (
            <div key={item.id} className="card" style={{ display: 'flex', flexDirection: 'row', padding: '1rem', alignItems: 'center' }}>
              <div style={{ flexGrow: 1 }}>
                <h3 style={{ margin: 0, fontSize: '1.2rem' }}>{item.name}</h3>
                <p style={{ color: 'var(--text-secondary)', margin: '0.5rem 0 0 0' }}>Book ID: {item.id.substring(0,8)}...</p>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '2rem' }}>
                <span style={{ fontSize: '1.2rem', fontWeight: 'bold', color: 'var(--accent-color)' }}>
                  ${item.price}
                </span>
                <button 
                  onClick={() => removeFromCart(item.id)}
                  style={{ background: 'transparent', border: 'none', color: '#ef4444', cursor: 'pointer', padding: '0.5rem' }}
                  title="Remove"
                >
                  <Trash2 size={20} />
                </button>
              </div>
            </div>
          ))}
        </div>

        {/* Checkout Summary panel */}
        <div className="card" style={{ padding: '2rem', position: 'sticky', top: '2rem' }}>
          <h2 style={{ borderBottom: '1px solid var(--border-color)', paddingBottom: '1rem', marginBottom: '1rem' }}>
            Summary
          </h2>
          <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem', color: 'var(--text-secondary)' }}>
            <span>Items ({cart.length})</span>
            <span>
              ${cart.reduce((sum, item) => sum + item.price, 0)}
            </span>
          </div>
          
          <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: '1rem', paddingTop: '1rem', borderTop: '1px solid var(--border-color)', fontSize: '1.2rem', fontWeight: 'bold' }}>
            <span>Total Verified</span>
            <span style={{ color: 'var(--accent-color)' }}>${totalAmount}</span>
          </div>

          <button 
            className="btn" 
            style={{ width: '100%', marginTop: '2rem', padding: '1rem', fontSize: '1.1rem', display: 'flex', justifyContent: 'center', gap: '0.5rem' }}
            onClick={handleCheckout}
            disabled={loading}
          >
            {loading ? 'Processing...' : (
               <>
                 Proceed to Checkout
                 <ArrowRight size={20} />
               </>
            )}
          </button>
          
          {!isAuthenticated && (
            <p style={{ textAlign: 'center', color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '1rem' }}>
              You will be asked to log in.
            </p>
          )}
        </div>
      </div>
    </div>
  );
};

export default Cart;
