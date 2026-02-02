import React from 'react';

/**
 * Loading component - displays a spinner during async operations
 */
const Loading = ({ message = 'Loading...' }) => {
  return (
    <div className="loading">
      <div className="spinner"></div>
      <p>{message}</p>
    </div>
  );
};

export default Loading;
