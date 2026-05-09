import { useEffect, useRef, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client/dist/sockjs.min.js';
import { useAuthStore } from '@/store/authStore';

interface Notification {
  type: string;
  message: string;
  status: string;
  timestamp: number;
}

export function useWebSocket() {
  const { user, isAuthenticated } = useAuthStore();
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const stompClient = useRef<Client | null>(null);
  const [connected, setConnected] = useState(false);

  useEffect(() => {
    if (!isAuthenticated || !user) return;

    const client = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        setConnected(true);
        client.subscribe(`/user/${user.id}/queue/notifications`, (message) => {
          const notification: Notification = JSON.parse(message.body);
          setNotifications((prev) => [notification, ...prev].slice(0, 50));
        });
      },
      onStompError: (frame) => {
        console.error('WebSocket error:', frame.headers['message']);
        setConnected(false);
      },
    });

    client.activate();
    stompClient.current = client;

    return () => {
      client.deactivate();
      setConnected(false);
    };
  }, [isAuthenticated, user]);

  return { notifications, connected };
}
