import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import PrivateRoute from './components/PrivateRoute';
import Navbar from './components/Navbar';

// pages
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import TaskList from './pages/TaskList';
import TaskDetail from './pages/TaskDetail';
import CreateTask from './pages/CreateTask';
import EditTask from './pages/EditTask';
import UserList from './pages/UserList';

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="app">
          <Navbar />
          <main className="main-content">
            <Routes>
              {/* anyone can access */}
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              
              {/* need to be logged in */}
              <Route path="/dashboard" element={
                <PrivateRoute><Dashboard /></PrivateRoute>
              } />
              
              <Route path="/tasks" element={
                <PrivateRoute><TaskList /></PrivateRoute>
              } />
              
              <Route path="/tasks/:id" element={
                <PrivateRoute><TaskDetail /></PrivateRoute>
              } />
              
              {/* manager only */}
              <Route path="/tasks/create" element={
                <PrivateRoute requiredRole="MANAGER"><CreateTask /></PrivateRoute>
              } />
              
              <Route path="/tasks/:id/edit" element={
                <PrivateRoute requiredRole="MANAGER"><EditTask /></PrivateRoute>
              } />
              
              {/* admin only - might add more admin routes later */}
              <Route path="/users" element={
                <PrivateRoute requiredRole="ADMIN"><UserList /></PrivateRoute>
              } />
              
              {/* catch all */}
              <Route path="/" element={<Navigate to="/dashboard" replace />} />
              <Route path="*" element={<Navigate to="/dashboard" replace />} />
            </Routes>
          </main>
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;
