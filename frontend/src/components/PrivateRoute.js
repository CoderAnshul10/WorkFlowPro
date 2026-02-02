import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/**
 * PrivateRoute component - protects routes from unauthenticated access
 * 
 * @param {React.ReactNode} children - The component to render if authenticated
 * @param {string} requiredRole - Optional role required to access this route
 */
const PrivateRoute = ({ children, requiredRole }) => {
  const { isAuthenticated, user } = useAuth();

  // If not authenticated, redirect to login
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace />;
  }

  // If a specific role is required, check if user has it
  if (requiredRole) {
    // Admin can access everything
    if (user?.role === 'ADMIN') {
      return children;
    }
    
    // Check if user has the required role
    if (user?.role !== requiredRole) {
      // Redirect to dashboard if user doesn't have permission
      return <Navigate to="/dashboard" replace />;
    }
  }

  return children;
};

export default PrivateRoute;
