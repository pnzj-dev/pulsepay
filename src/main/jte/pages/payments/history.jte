@param java.util.List<com.pulsepay.entity.Payment> payments
@param String authUser = null
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Payment History — PulsePay</title>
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
                        <a href="/payments/history" class="px-3 py-2 text-sm font-medium text-indigo-600 bg-indigo-50 rounded-md">History</a>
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

    <main class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between items-center mb-6">
            <h2 class="text-2xl font-bold text-gray-900">Payment History</h2>
            <button data-on:click="@get('/payments/history/rows')"
                    class="px-4 py-2 text-sm bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors">
                Refresh
            </button>
        </div>

        <div class="bg-white rounded-xl shadow-sm border border-gray-200">
            <div class="overflow-x-auto">
                @if(payments.isEmpty())
                <div class="p-6 text-center text-gray-500">
                    <p>No payment history yet.</p>
                    <a href="/payments/send" class="mt-3 inline-block px-4 py-2 bg-indigo-600 text-white text-sm rounded-lg hover:bg-indigo-700">Send Your First Payment</a>
                </div>
                @else
                <table class="w-full">
                    <thead class="bg-gray-50">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Date</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Amount</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Stripe ID</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Description</th>
                        </tr>
                    </thead>
                    <tbody id="payment-rows">
                        @for(var payment : payments)
                        <tr class="border-b border-gray-100 hover:bg-gray-50">
                            <td class="px-6 py-3 text-sm text-gray-600">${payment.getCreatedAt().toString().substring(0, 16).replace("T", " ")}</td>
                            <td class="px-6 py-3 text-sm font-medium">$${"%.2f".formatted(payment.getAmount())}</td>
                            <td class="px-6 py-3">
                                <span class="px-2 py-1 text-xs rounded-full ${payment.getStatus().name().equals("SUCCEEDED") ? "text-green-700 bg-green-50" : "text-red-700 bg-red-50"}">${payment.getStatus()}</span>
                            </td>
                            <td class="px-6 py-3 text-xs text-gray-500 font-mono">${payment.getStripePaymentIntentId().substring(0, 8)}...</td>
                            <td class="px-6 py-3 text-sm text-gray-600">${payment.getDescription() != null ? payment.getDescription() : ""}</td>
                        </tr>
                        @endfor
                    </tbody>
                </table>
                @endif
            </div>
        </div>
    </main>

    <footer class="border-t border-gray-200 mt-12">
        <div class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
            <p class="text-center text-xs text-gray-400">PulsePay &mdash; Demo Payment Application</p>
        </div>
    </footer>
</body>
</html>
