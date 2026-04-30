import { useState, useEffect } from 'react';
import api from '../services/api';
import BookCard from '../components/BookCard';
import { BookX } from 'lucide-react';

const Home = () => {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchBooks = async () => {
      try {
        const response = await api.get('/api/books');
        setBooks(response.data);
        setError(null);
      } catch (err) {
        console.error("Error fetching books:", err);
        if (err.response && err.response.status === 401) {
          setError("Please log in to view our catalog.");
        } else {
          setError("Failed to load books. Please try again later.");
        }
      } finally {
        setLoading(false);
      }
    };

    fetchBooks();
  }, []);

  if (loading) {
    return (
      <div className="loader-container">
        <div className="loader"></div>
      </div>
    );
  }

  if (error) {
    return <div className="error-message">{error}</div>;
  }

  return (
    <div style={{ padding: '2rem 0' }}>
      <div style={{ textAlign: 'center', marginBottom: '3rem' }}>
        <h1 style={{ fontSize: '3rem', marginBottom: '1rem', background: 'linear-gradient(to right, #818cf8, #c084fc)', WebkitBackgroundClip: 'text', color: 'transparent' }}>
          Discover Your Next Great Read
        </h1>
        <p style={{ color: 'var(--text-secondary)', fontSize: '1.2rem', maxWidth: '600px', margin: '0 auto' }}>
          Explore our vast catalog of e-books covering all genres and subjects.
        </p>
      </div>

      {books.length === 0 ? (
        <div style={{ textAlign: 'center', padding: '4rem', color: 'var(--text-secondary)' }}>
          <BookX size={64} style={{ margin: '0 auto', marginBottom: '1rem', opacity: 0.5 }} />
          <h2>No books found</h2>
          <p>Check back later for new arrivals.</p>
        </div>
      ) : (
        <div className="grid">
          {books.map((book) => (
            <BookCard key={book.id} book={book} />
          ))}
        </div>
      )}
    </div>
  );
};

export default Home;
