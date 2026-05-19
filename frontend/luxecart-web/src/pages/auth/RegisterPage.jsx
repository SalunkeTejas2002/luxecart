import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Eye, EyeOff, Loader2 } from 'lucide-react';
import { AuthCard } from '@/components/auth/AuthCard';
import { Input } from '@/components/ui/input';
import { Button } from '@/components/ui/button';
import { useAuth } from '@/hooks/useAuth';
import { registerSchema } from '@/lib/authSchemas';
import { ROUTES } from '@/config/routes';

const inputClass =
  'border-white/15 bg-white/10 text-white placeholder:text-white/40 focus:border-luxe-gold focus:ring-luxe-gold/30';
const labelClass = 'text-white/80';

export function RegisterPage() {
  const { register: registerUser, isLoading } = useAuth();
  const [showPassword, setShowPassword] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({
    resolver: zodResolver(registerSchema),
    defaultValues: { email: '', password: '', confirmPassword: '' },
  });

  const onSubmit = async ({ email, password }) => {
    await registerUser({ email, password });
  };

  return (
    <AuthCard
      title="Create account"
      subtitle="Join LuxeCart for exclusive luxury access"
      footer={
        <p className="mt-6 text-center text-sm text-white/60">
          Already have an account?{' '}
          <Link to={ROUTES.login} className="font-medium text-luxe-gold hover:underline">
            Sign in
          </Link>
        </p>
      }
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
        <Input
          label="Email"
          labelClassName={labelClass}
          type="email"
          autoComplete="email"
          placeholder="you@example.com"
          className={inputClass}
          error={errors.email?.message}
          {...register('email')}
        />

        <div className="relative">
          <Input
            label="Password"
            labelClassName={labelClass}
            type={showPassword ? 'text' : 'password'}
            autoComplete="new-password"
            placeholder="Min. 8 chars, upper, lower, digit, symbol"
            className={inputClass}
            error={errors.password?.message}
            {...register('password')}
          />
          <button
            type="button"
            onClick={() => setShowPassword((v) => !v)}
            className="absolute right-3 top-9 text-white/50 hover:text-white"
            aria-label={showPassword ? 'Hide password' : 'Show password'}
          >
            {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
          </button>
        </div>

        <Input
          label="Confirm password"
          labelClassName={labelClass}
          type={showPassword ? 'text' : 'password'}
          autoComplete="new-password"
          placeholder="Repeat password"
          className={inputClass}
          error={errors.confirmPassword?.message}
          {...register('confirmPassword')}
        />

        <Button type="submit" className="w-full" size="lg" disabled={isLoading}>
          {isLoading ? (
            <>
              <Loader2 className="h-4 w-4 animate-spin" />
              Creating account…
            </>
          ) : (
            'Create account'
          )}
        </Button>
      </form>
    </AuthCard>
  );
}
