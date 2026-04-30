import { Link } from 'react-router-dom';
import { BookOpen, ShoppingCart, Check } from 'lucide-react';
import { useCart } from '../providers/CartProvider';

const BookCard = ({ book }) => {
  const { cart, addToCart } = useCart();
  const isInCart = cart.some(item => item.id === book.id);

  return (
    <div className="card">
      {book.imageUrl ? (
        <div className="card-img-container">
          <img src={book.imageUrl} alt={book.title} className="card-img" />
        </div>
      ) : (
        <div className="card-img-placeholder">
          <BookOpen size={64} opacity={0.5} />
        </div>
      )}
      <div className="card-content">
        <h3 className="card-title">{book.title}</h3>
        <p className="card-author">By {book.author}</p>
        <div className="card-footer" style={{ display: 'flex', gap: '0.5rem', alignItems: 'center', marginTop: '1rem' }}>
          <span className="card-price" style={{ flexGrow: 1 }}>${book.prise || book.price || 0}</span>
          <button 
            className="btn btn-secondary" 
            onClick={() => addToCart(book)} 
            disabled={isInCart}
            style={{ padding: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.3rem', opacity: isInCart ? 0.7 : 1 }} 
            title={isInCart ? "In Cart" : "Add to Cart"}
          >
            {isInCart ? <Check size={18} /> : <ShoppingCart size={18} />}
          </button>
          <Link to={`/app/book/${book.id}`} className="btn" style={{ padding: '0.5rem 1rem' }}>Details</Link>
        </div>
      </div>
    </div>
  );
};

export default BookCard;
