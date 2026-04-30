import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../providers/AuthProvider';
import { useCart } from '../providers/CartProvider';
import { ArrowLeft, BookOpen, ShoppingCart, Check } from 'lucide-react';

const BookDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const { cart, addToCart } = useCart();
  const [book, setBook] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const isInCart = cart.some(item => item.id === id);

  useEffect(() => {
    const fetchBook = async () => {
      try {
        const response = await api.get(`/api/books/${id}`);
        setBook(response.data);
        setError(null);
      } catch (err) {
        console.error("Error fetching book:", err);
        if (err.response && err.response.status === 401) {
          setError("Please log in to view book details.");
        } else {
          setError("Failed to load book details. It might have been removed.");
        }
      } finally {
        setLoading(false);
      }
    };

    fetchBook();
  }, [id]);

  if (loading) {
    return (
      <div className="loader-container">
        <div className="loader"></div>
      </div>
    );
  }

  if (error || !book) {
    return (
      <div className="container" style={{ padding: '4rem 0' }}>
        <button className="btn btn-secondary" onClick={() => navigate(-1)} style={{ marginBottom: '2rem' }}>
          <ArrowLeft size={18} /> Back
        </button>
        <div className="error-message">{error || "Book not found"}</div>
      </div>
    );
  }

  return (
    <div className="container" style={{ paddingBottom: '4rem' }}>
      <button className="btn btn-secondary" onClick={() => navigate(-1)} style={{ margin: '2rem 0' }}>
        <ArrowLeft size={18} /> Back to Catalog
      </button>

      <div className="details-container">
        {book.imageUrl ? (
          <img src={book.imageUrl} alt={book.title} className="details-image" style={{ objectFit: 'cover', width: '100%', height: '500px' }} />
        ) : (
          <div className="details-image card-img-placeholder" style={{ height: '500px' }}>
            <BookOpen size={120} opacity={0.3} />
          </div>
        )}

        <div className="details-info">
          <h1 className="details-title">{book.title}</h1>
          <p style={{ fontSize: '1.25rem', color: 'var(--text-secondary)' }}>By {book.author}</p>
          
          <div className="details-meta">
            {book.pages && <span className="meta-tag">{book.pages} Pages</span>}
            {book.language && <span className="meta-tag">{book.language}</span>}
            <span className="meta-tag" style={{ border: '1px solid var(--accent-color)', color: '#fff' }}>
              ${book.prise || book.price || 0}
            </span>
          </div>

          <div style={{ marginTop: '1rem' }}>
            <h3 style={{ marginBottom: '0.5rem', color: '#fff' }}>Description</h3>
            <p className="details-description">
              {book.description || "No description available for this book."}
            </p>
          </div>

          <div style={{ marginTop: 'auto', paddingTop: '2rem', display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
             {isInCart ? (
               <button className="btn btn-secondary" style={{ fontSize: '1.1rem', padding: '1rem 2rem', opacity: 0.8, cursor: 'default' }} disabled>
                 <Check size={20} />
                 In Cart
               </button>
             ) : (
               <button className="btn" style={{ fontSize: '1.1rem', padding: '1rem 2rem' }} onClick={() => addToCart(book)}>
                 <ShoppingCart size={20} />
                 Add to Cart
               </button>
             )}
             {isInCart && (
                <button className="btn" style={{ fontSize: '1.1rem', padding: '1rem 2rem' }} onClick={() => navigate('/app/cart')}>
                 Go to Cart
               </button>
             )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default BookDetails;
