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
import { useNavigate } from "react-router-dom"; // We use this to redirect manually
import api from "../lib/api";

export default function RegisterPage() {
  const navigate = useNavigate();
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
      await api.post("/auth/register", data);
      navigate("/login");
    } catch (err: any) {
      console.error(err);
      setErrorMsg("Registration failed. Email might be taken.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex h-screen w-screen items-center justify-center bg-gray-50 dark:bg-gray-900">
      <Card className="w-full max-w-md p-4">
        <CardHeader className="flex flex-col gap-1">
          <h1 className="text-2xl font-bold">Create an Account</h1>
          <p className="text-sm text-gray-500">Join us to manage your tasks</p>
        </CardHeader>
        <Divider />
        <CardBody>
          <form
            onSubmit={handleSubmit(onSubmit)}
            className="flex flex-col gap-4"
          >
            {errorMsg && (
              <div className="text-red-500 text-sm text-center">{errorMsg}</div>
            )}

            <Input
              label="Full Name"
              placeholder="John Doe"
              {...register("name", { required: true })}
              errorMessage={errors.name && "Name is required"}
              isInvalid={!!errors.name}
            />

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
              placeholder="Create a password"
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
              Sign Up
            </Button>
          </form>
        </CardBody>
        <CardFooter className="justify-center">
          <p className="text-sm text-gray-500">
            Already have an account? <Link href="/login">Log In</Link>
          </p>
        </CardFooter>
      </Card>
    </div>
  );
}
