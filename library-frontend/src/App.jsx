import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import Home from './pages/Home';
import BookDetails from './pages/BookDetails';
import AdminDashboard from './pages/AdminDashboard';
import Cart from './pages/Cart';
import MyBooks from './pages/MyBooks';
import Orders from './pages/Orders';
import { useAuth } from './providers/AuthProvider';

function App() {
  const { isInitializing } = useAuth();

  if (isInitializing) {
    return (
      <div className="loader-container">
        <div className="loader"></div>
      </div>
    );
  }

  return (
    <Router>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/app/" element={<Home />} />
          <Route path="/app/book/:id" element={<BookDetails />} />
          <Route path="/app/cart" element={<Cart />} />
          <Route path="/app/my-books" element={<MyBooks />} />
          <Route path="/app/orders" element={<Orders />} />
          <Route path="/app/adminUI" element={<AdminDashboard />} />
        </Routes>
      </main>
    </Router>
  );
}

export default App;
