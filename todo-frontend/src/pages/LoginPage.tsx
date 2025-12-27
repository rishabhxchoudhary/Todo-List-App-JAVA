import { useState } from "react";
import { useForm } from "react-hook-form";
import {
  Input,
  Button,
  Card,
  CardHeader,
  CardBody,
  CardFooter,
  Divider,
  Link,
} from "@heroui/react";
import { useAuth } from "../context/AuthContext";
import api from "../lib/api";

export default function LoginPage() {
  const { login } = useAuth();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm();
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState("");

  const onSubmit = async (data: any) => {
    setLoading(true);
    setErrorMsg("");
    try {
      const response = await api.post("/auth/login", data);
      const { token } = response.data;
      login(token);
    } catch (err: any) {
      console.error(err);
      setErrorMsg("Invalid email or password");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex h-screen w-screen items-center justify-center bg-gray-50 dark:bg-gray-900">
      <Card className="w-full max-w-md p-4">
        <CardHeader className="flex flex-col gap-1">
          <h1 className="text-2xl font-bold">Welcome Back</h1>
          <p className="text-sm text-gray-500">Log in to access your tasks</p>
        </CardHeader>
        <Divider />
        <CardBody>
          <form
            onSubmit={handleSubmit(onSubmit)}
            className="flex flex-col gap-4"
          >
            {/* Error Message */}
            {errorMsg && (
              <div className="text-red-500 text-sm text-center">{errorMsg}</div>
            )}

            <Input
              label="Email"
              placeholder="Enter your email"
              type="email"
              {...register("email", { required: true })}
              errorMessage={errors.email && "Email is required"}
              isInvalid={!!errors.email}
            />

            <Input
              label="Password"
              placeholder="Enter your password"
              type="password"
              {...register("password", { required: true, minLength: 6 })}
              errorMessage={
                errors.password && "Password must be at least 6 chars"
              }
              isInvalid={!!errors.password}
            />

            <Button
              type="submit"
              color="primary"
              isLoading={loading}
              className="w-full"
            >
              Log In
            </Button>
          </form>
        </CardBody>
        <CardFooter className="justify-center">
          <p className="text-sm text-gray-500">
            Don't have an account? <Link href="/register">Sign up</Link>
          </p>
        </CardFooter>
      </Card>
    </div>
  );
}
