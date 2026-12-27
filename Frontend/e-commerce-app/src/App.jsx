import { useState, useEffect } from 'react';
import './App.css';

function App() {
  const [post, setPost] = useState({ title: '', body: '' });
  const [error, setError] = useState(null);

  useEffect(() => {
    async function fetchData() {
      try {
        const response = await fetch('https://jsonplaceholder.typicode.com/posts/1');
          if (!response.ok) {
            throw new Error('Failed to load data');
          }
        const data = await response.json();
        
        setPost({ title: data.title, body: data.body });
      } 
      catch (err) {
        console.error('Failed to fetch data:', err);
      
        setError(err.message);
      }
    }

    fetchData();
  
  }, []); // Empty dependency array ensures this runs only once on mount

  if (error) {
    return <p>Error: {error}</p>;
  }

  return (
    <>
      <h3>welcome to AI Era</h3>
      <h5>{post.title}</h5>
      <p>{post.body}</p>
    </>
  );
}

export default App;
