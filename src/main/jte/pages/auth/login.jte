@param com.pulsepay.dto.LoginRequest loginRequest
@param String error = null
@param String success = null
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login — PulsePay</title>
    <script type="module" src="https://cdn.jsdelivr.net/gh/starfederation/datastar@v1.0.2/bundles/datastar.js"></script>
    <link rel="stylesheet" href="/css/output.css">
</head>
<body class="bg-gray-50 min-h-screen flex items-center justify-center">
    <div class="w-full max-w-md">
        <div class="text-center mb-8">
            <h1 class="text-3xl font-bold text-indigo-600">PulsePay</h1>
            <p class="text-gray-500 mt-2">Sign in to your account</p>
        </div>

        <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-8">
            @if(error != null)
            <div class="mb-4 rounded-lg bg-red-50 p-3 border border-red-200">
                <p class="text-red-700 text-sm">${error}</p>
            </div>
            @endif

            @if(success != null)
            <div class="mb-4 rounded-lg bg-green-50 p-3 border border-green-200">
                <p class="text-green-700 text-sm">${success}</p>
            </div>
            @endif

            <form action="/auth/login" method="post" class="space-y-5">
                <div>
                    <label for="username" class="block text-sm font-medium text-gray-700 mb-1">Email</label>
                    <input type="email" name="username" id="username" required autofocus
                           class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm">
                </div>
                <div>
                    <label for="password" class="block text-sm font-medium text-gray-700 mb-1">Password</label>
                    <input type="password" name="password" id="password" required
                           class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm">
                </div>
                <button type="submit"
                        class="w-full py-2.5 px-4 bg-indigo-600 text-white text-sm font-medium rounded-lg hover:bg-indigo-700 focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2 transition-colors">
                    Sign In
                </button>
            </form>

            <p class="mt-6 text-center text-sm text-gray-500">
                Don't have an account?
                <a href="/auth/register" class="text-indigo-600 hover:text-indigo-500 font-medium">Register</a>
            </p>
        </div>

        <div class="mt-4 text-center">
            <p class="text-xs text-gray-400">Demo: admin@pulsepay.com / admin123 or demo@pulsepay.com / demo123</p>
        </div>
    </div>
</body>
</html>
