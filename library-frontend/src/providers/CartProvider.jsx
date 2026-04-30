import { createContext, useContext, useState, useEffect } from 'react';

const CartContext = createContext(null);

export const CartProvider = ({ children }) => {
  const [cart, setCart] = useState(() => {
    const savedCart = localStorage.getItem('cart');
    return savedCart ? JSON.parse(savedCart) : [];
  });

  useEffect(() => {
    localStorage.setItem('cart', JSON.stringify(cart));
  }, [cart]);

  const addToCart = (book) => {
    setCart((prevCart) => {
      // Check if item is already in cart to avoid duplicates if 1 quantity max is desired
      const isAlreadyInCart = prevCart.some(item => item.id === book.id);
      if (isAlreadyInCart) {
        return prevCart; // Don't add duplicate
      }
      
      const price = book.price || book.prise || 0;
      
      const newItem = {
        id: book.id,
        name: book.title, // Backend uses title, but Item uses name
        price: Number(price)
      };
      
      return [...prevCart, newItem];
    });
  };

  const removeFromCart = (id) => {
    setCart((prevCart) => prevCart.filter((item) => item.id !== id));
  };

  const clearCart = () => {
    setCart([]);
  };

  return (
    <CartContext.Provider value={{ cart, addToCart, removeFromCart, clearCart }}>
      {children}
    </CartContext.Provider>
  );
};

export const useCart = () => useContext(CartContext);
