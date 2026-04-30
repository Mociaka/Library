import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api, { orderApi } from '../services/api';
import { BookHeart, BookX, BookOpen, Download } from 'lucide-react';

const MyBooks = () => {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchMyBooks = async () => {
      try {
        const response = await orderApi.get('/api/orders/my-books');
        setBooks(response.data);
        setError(null);
      } catch (err) {
        console.error("Error fetching my books:", err);
        setError("Failed to load your purchased books. Please try again.");
      } finally {
        setLoading(false);
      }
    };

    fetchMyBooks();
  }, []);

  const handleDownload = async (bookId, bookName) => {
    try {
      const response = await api.get('/api/books/download', {
        params: { bookId }
      });
      const url = response.data;
      if (url) {
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('target', '_blank');
        link.setAttribute('download', `${bookName}.pdf`);
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
      }
    } catch (err) {
      console.error("Error getting download link:", err);
      alert("Failed to get download link. Please try again.");
    }
  };

  if (loading) {
    return (
      <div className="loader-container">
        <div className="loader"></div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container" style={{ padding: '4rem 0' }}>
        <div className="error-message">{error}</div>
      </div>
    );
  }

  return (
    <div className="container" style={{ padding: '4rem 0' }}>
      <h1 style={{ marginBottom: '2rem', display: 'flex', alignItems: 'center', gap: '0.7rem' }}>
        <BookHeart size={32} color="var(--accent-color)" />
        My Library
      </h1>
      
      <p style={{ color: 'var(--text-secondary)', marginBottom: '3rem', fontSize: '1.1rem' }}>
        Here are all the books you have purchased. Read them anytime or download the PDFs.
      </p>

      {books.length === 0 ? (
        <div style={{ textAlign: 'center', padding: '4rem', background: 'var(--bg-secondary)', borderRadius: '1rem', border: '1px solid var(--border-color)' }}>
          <BookX size={64} style={{ margin: '0 auto', marginBottom: '1rem', opacity: 0.3 }} />
          <h2>You don't own any books yet.</h2>
          <p style={{ color: 'var(--text-secondary)', marginBottom: '2rem' }}>
            Head over to the catalog to find your next great read.
          </p>
          <Link to="/app/" className="btn">
            Browse Catalog
          </Link>
        </div>
      ) : (
        <div className="grid">
          {books.map((book, index) => (
            <div key={`${book.id}-${index}`} className="card">
              <div className="card-img-placeholder" style={{ height: '200px' }}>
                 {/* Items returned from the server only have id, name, price. So we mock the image */}
                 <BookOpen size={48} opacity={0.3} />
              </div>
              <div className="card-content">
                <h3 className="card-title">{book.name}</h3>
                <p className="card-author" style={{ fontSize: '0.9rem' }}>Book ID: {book.id.substring(0,8)}...</p>
                <div className="card-footer" style={{ marginTop: '1.5rem' }}>
                  <button 
                    className="btn" 
                    onClick={() => handleDownload(book.id, book.name)}
                    style={{ width: '100%', display: 'flex', justifyContent: 'center', gap: '0.5rem', background: 'var(--success-color)' }}
                  >
                    <Download size={18} />
                    Download PDF
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyBooks;
