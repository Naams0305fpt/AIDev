import React, {
  createContext,
  useContext,
  useState,
  useEffect,
  ReactNode,
} from "react";
import axios from "axios";

interface DepartmentDto {
  deptId: number;
  name: string;
}

interface UserDto {
  empId: string;
  firstname: string;
  email: string;
  department: DepartmentDto;
}

interface LoginResponse {
  token: string;
  tokenType: string;
  user: UserDto;
}

interface AuthContextType {
  user: UserDto | null;
  token: string | null;
  login: (empId: string, password: string) => Promise<void>;
  logout: () => void;
  isAuthenticated: boolean;
  isLoading: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [user, setUser] = useState<UserDto | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // Load user and token from localStorage on mount
  useEffect(() => {
    const storedToken = localStorage.getItem("token");
    const storedUser = localStorage.getItem("user");

    if (storedToken && storedUser) {
      setToken(storedToken);
      setUser(JSON.parse(storedUser));
      // Set default Authorization header for future requests
      axios.defaults.headers.common["Authorization"] = `Bearer ${storedToken}`;
    }
    setIsLoading(false);
  }, []);

  const login = async (empId: string, password: string): Promise<void> => {
    try {
      const response = await axios.post<LoginResponse>("/api/auth/login", {
        empId,
        password,
      });

      const { token, user } = response.data;

      // Save to localStorage
      localStorage.setItem("token", token);
      localStorage.setItem("user", JSON.stringify(user));

      // Update state
      setToken(token);
      setUser(user);

      // Set default Authorization header for future requests
      axios.defaults.headers.common["Authorization"] = `Bearer ${token}`;
    } catch (error) {
      // Handle axios-specific errors
      if (axios.isAxiosError(error)) {
        // Network or server connection errors
        if (!error.response) {
          throw new Error(
            "Unable to connect to server. Please check your connection."
          );
        }

        // Handle specific HTTP status codes
        const status = error.response.status;
        const errorMessage =
          error.response.data?.message || error.response.data?.error;

        switch (status) {
          case 401:
          case 403:
            throw new Error(errorMessage || "Invalid employee ID or password");
          case 500:
            throw new Error("Server error. Please try again later.");
          case 503:
            throw new Error(
              "Service temporarily unavailable. Please try again later."
            );
          default:
            throw new Error(errorMessage || "Login failed. Please try again.");
        }
      }

      // Handle non-axios errors
      if (error instanceof Error) {
        throw error;
      }

      throw new Error("An unexpected error occurred");
    }
  };

  const logout = (): void => {
    // Clear localStorage
    localStorage.removeItem("token");
    localStorage.removeItem("user");

    // Clear state
    setToken(null);
    setUser(null);

    // Remove default Authorization header
    delete axios.defaults.headers.common["Authorization"];
  };

  const value: AuthContextType = {
    user,
    token,
    login,
    logout,
    isAuthenticated: !!token && !!user,
    isLoading,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};
