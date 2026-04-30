import { useState, useEffect } from 'react';
import api from '../services/api';
import BookForm from '../components/BookForm';
import { Edit2, Trash2, Plus, AlertCircle } from 'lucide-react';

const AdminDashboard = () => {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  // State for Create/Edit
  const [isEditing, setIsEditing] = useState(false);
  const [currentBook, setCurrentBook] = useState(null);

  useEffect(() => {
    fetchBooks();
  }, []);

  const fetchBooks = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/books');
      setBooks(response.data);
      setError(null);
    } catch (err) {
      console.error("Error fetching books:", err);
      setError("Failed to load generic data from the server. Check your connection.");
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this book?")) return;
    try {
      await api.delete(`/api/books/${id}`);
      setBooks(books.filter((b) => b.id !== id));
    } catch (err) {
      console.error("Error deleting book:", err);
      alert("Failed to delete the book.");
    }
  };

  const openForm = (book = null) => {
    setCurrentBook(book);
    setIsEditing(true);
  };

  const closeForm = (shouldRefresh = false) => {
    setIsEditing(false);
    setCurrentBook(null);
    if (shouldRefresh) {
      fetchBooks();
    }
  };

  if (loading && books.length === 0) {
    return (
      <div className="loader-container">
        <div className="loader"></div>
      </div>
    );
  }

  return (
    <div className="container" style={{ padding: '3rem 0' }}>
      <div className="admin-header">
        <h1>Admin Dashboard</h1>
        {!isEditing && (
          <button className="btn" onClick={() => openForm(null)}>
            <Plus size={18} />
            Add New Book
          </button>
        )}
      </div>

      {error && (
        <div className="error-message">
          <AlertCircle style={{ marginBottom: '1rem', margin: '0 auto', display: 'block' }} size={32} />
          {error}
        </div>
      )}

      {isEditing ? (
        <BookForm book={currentBook} onClose={closeForm} />
      ) : (
        <div style={{ overflowX: 'auto' }}>
          <table className="admin-table">
            <thead>
              <tr>
                <th>Preview</th>
                <th>Title</th>
                <th>Author</th>
                <th>Price</th>
                <th>Language</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {books.map((book) => (
                <tr key={book.id}>
                  <td style={{ width: '80px' }}>
                    {book.imageUrl ? (
                      <img src={book.imageUrl} alt={book.title} style={{ width: '50px', height: '50px', objectFit: 'cover', borderRadius: '4px' }} />
                    ) : (
                      <div style={{ width: '50px', height: '50px', background: 'rgba(255,255,255,0.1)', borderRadius: '4px' }}></div>
                    )}
                  </td>
                  <td>{book.title}</td>
                  <td>{book.author}</td>
                  <td>${book.prise || book.price || 0}</td>
                  <td>{book.language || '-'}</td>
                  <td style={{ textAlign: 'right' }}>
                    <button className="admin-action-btn" onClick={() => openForm(book)} title="Edit">
                      <Edit2 size={18} />
                    </button>
                    <button className="admin-action-btn delete" onClick={() => handleDelete(book.id)} title="Delete">
                      <Trash2 size={18} />
                    </button>
                  </td>
                </tr>
              ))}
              {books.length === 0 && !loading && (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', padding: '3rem', color: 'var(--text-secondary)' }}>
                    No books found. Create one.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default AdminDashboard;
