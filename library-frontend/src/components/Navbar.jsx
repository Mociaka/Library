import { Link } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';
import { useCart } from '../providers/CartProvider';
import { Library, LogIn, LogOut, User, Settings, ShoppingCart, BookHeart } from 'lucide-react';

const Navbar = () => {
  const { isAuthenticated, login, logout, user } = useAuth();
  const { cart } = useCart();

  return (
    <nav className="navbar">
      <div className="container navbar-container">
        <Link to="/app/" className="logo">
          <Library size={28} />
          E-Library
        </Link>
        <div className="nav-actions" style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
          <Link to="/app/adminUI" style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', color: 'var(--text-secondary)', textDecoration: 'none' }}>
            <Settings size={18} />
            Admin
          </Link>
          
          <Link to="/app/cart" style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', color: 'var(--text-secondary)', textDecoration: 'none', position: 'relative', marginRight: cart.length > 0 ? '0.8rem' : '0' }}>
            <ShoppingCart size={18} />
            Cart
            {cart.length > 0 && (
              <span style={{ position: 'absolute', top: '-8px', right: '-20px', background: 'var(--accent-color)', color: '#fff', fontSize: '0.7rem', fontWeight: 'bold', padding: '0.1rem 0.4rem', borderRadius: '10px' }}>
                {cart.length}
              </span>
            )}
          </Link>

          {isAuthenticated ? (
            <>
              <Link to="/app/my-books" style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', color: 'var(--text-secondary)', textDecoration: 'none' }}>
                <BookHeart size={18} />
                My Books
              </Link>
              <Link to="/app/orders" style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', color: 'var(--text-secondary)', textDecoration: 'none' }}>
                <ShoppingCart size={18} />
                Orders
              </Link>
              <span className="user-greeting" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-secondary)', marginLeft: '0.5rem' }}>
                <User size={18} />
                Hi, {user?.name || user?.preferred_username || 'User'}
              </span>
              <button className="btn btn-secondary" onClick={logout}>
                <LogOut size={18} />
                Logout
              </button>
            </>
          ) : (
            <button className="btn" onClick={login}>
              <LogIn size={18} />
              Login
            </button>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
