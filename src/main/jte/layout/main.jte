@param String title = "PulsePay"
@param String authUser = null
@param String error = null
@param String success = null
@param gg.jte.Content layoutContent = null
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${title} — PulsePay</title>
    <script type="module" src="https://cdn.jsdelivr.net/gh/starfederation/datastar@v1.0.2/bundles/datastar.js"></script>
    <link rel="stylesheet" href="/css/output.css">
</head>
<body class="bg-gray-50 min-h-screen font-sans antialiased">
    <nav class="bg-white border-b border-gray-200">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex justify-between h-16">
                <div class="flex items-center">
                    <a href="/" class="text-xl font-bold text-indigo-600">PulsePay</a>
                    <div class="hidden sm:ml-8 sm:flex sm:space-x-4">
                        <a href="/" class="px-3 py-2 text-sm font-medium text-gray-700 hover:text-indigo-600 rounded-md">Dashboard</a>
                        <a href="/payments/send" class="px-3 py-2 text-sm font-medium text-gray-700 hover:text-indigo-600 rounded-md">Send Money</a>
                        <a href="/payments/history" class="px-3 py-2 text-sm font-medium text-gray-700 hover:text-indigo-600 rounded-md">History</a>
                        <a href="/recurring/setup" class="px-3 py-2 text-sm font-medium text-gray-700 hover:text-indigo-600 rounded-md">Recurring</a>
                        <a href="/recurring/list" class="px-3 py-2 text-sm font-medium text-gray-700 hover:text-indigo-600 rounded-md">Subscriptions</a>
                    </div>
                </div>
                <div class="flex items-center space-x-3">
                    @if(authUser != null)
                    <span class="text-sm text-gray-600 hidden sm:inline">${authUser}</span>
                    @endif
                    <form action="/auth/logout" method="post" class="inline">
                        <button type="submit" class="px-3 py-2 text-sm font-medium text-gray-700 hover:text-red-600 rounded-md">
                            Logout
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </nav>

    <div id="alerts">
        @if(error != null)
        <div class="max-w-7xl mx-auto mt-4 px-4 sm:px-6 lg:px-8">
            <div class="rounded-lg bg-red-50 p-4 border border-red-200">
                <p class="text-red-800 text-sm">${error}</p>
            </div>
        </div>
        @endif
        @if(success != null)
        <div class="max-w-7xl mx-auto mt-4 px-4 sm:px-6 lg:px-8">
            <div class="rounded-lg bg-green-50 p-4 border border-green-200">
                <p class="text-green-800 text-sm">${success}</p>
            </div>
        </div>
        @endif
    </div>

    <main class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        ${layoutContent}
    </main>

    <footer class="border-t border-gray-200 mt-12">
        <div class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
            <p class="text-center text-xs text-gray-400">PulsePay &mdash; Demo Payment Application</p>
        </div>
    </footer>
</body>
</html>
