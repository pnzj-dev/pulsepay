@param com.pulsepay.dto.RecurringPaymentRequest request
@param String authUser = null
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Set Up Recurring Payment — PulsePay</title>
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
                        <a href="/recurring/setup" class="px-3 py-2 text-sm font-medium text-indigo-600 bg-indigo-50 rounded-md">Recurring</a>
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

    <main class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <h2 class="text-2xl font-bold text-gray-900 mb-6">Set Up Recurring Payment</h2>

        <div id="subscription-result"></div>

        <div id="subscription-form" class="bg-white rounded-xl shadow-sm border border-gray-200 p-6 max-w-lg">
            <p class="text-sm text-gray-500 mb-4">
                Set up automatic recurring payments (monthly or quarterly).
            </p>
            <form data-on:submit="@post('/recurring/setup')" class="space-y-4">
                <div>
                    <label for="amount" class="block text-sm font-medium text-gray-700 mb-1">Amount (USD)</label>
                    <input type="number" name="amount" id="amount" step="0.01" min="0.50" required
                           class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm">
                </div>
                <div>
                    <label for="interval" class="block text-sm font-medium text-gray-700 mb-1">Interval</label>
                    <select name="interval" id="interval"
                            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm">
                        <option value="MONTHLY">Monthly</option>
                        <option value="QUARTERLY">Quarterly</option>
                    </select>
                </div>
                <div>
                    <label for="cardNumber" class="block text-sm font-medium text-gray-700 mb-1">Card Number</label>
                    <input type="text" name="cardNumber" id="cardNumber" placeholder="4242 4242 4242 4242" required
                           class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm">
                </div>
                <div class="grid grid-cols-3 gap-3">
                    <div>
                        <label for="expMonth" class="block text-sm font-medium text-gray-700 mb-1">Month</label>
                        <input type="text" name="expMonth" id="expMonth" placeholder="MM" required
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm">
                    </div>
                    <div>
                        <label for="expYear" class="block text-sm font-medium text-gray-700 mb-1">Year</label>
                        <input type="text" name="expYear" id="expYear" placeholder="YY" required
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm">
                    </div>
                    <div>
                        <label for="cvc" class="block text-sm font-medium text-gray-700 mb-1">CVC</label>
                        <input type="text" name="cvc" id="cvc" placeholder="123" required
                               class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm">
                    </div>
                </div>
                <button type="submit"
                        class="w-full py-2.5 px-4 bg-indigo-600 text-white text-sm font-medium rounded-lg hover:bg-indigo-700 focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2 transition-colors">
                    Set Up Recurring Payment
                </button>
            </form>
            <p class="mt-4 text-xs text-gray-400 text-center">Test Card: 4242 4242 4242 4242 &bull; Any future expiry &bull; Any CVC</p>
        </div>
    </main>

    <footer class="border-t border-gray-200 mt-12">
        <div class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
            <p class="text-center text-xs text-gray-400">PulsePay &mdash; Demo Payment Application</p>
        </div>
    </footer>
</body>
</html>
