@param com.pulsepay.entity.User user
@param com.pulsepay.service.DashboardService.DashboardData data
@param String authUser = null
@param String error = null
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard — PulsePay</title>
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
                        <a href="/" class="px-3 py-2 text-sm font-medium text-indigo-600 bg-indigo-50 rounded-md">Dashboard</a>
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

    @if(error != null)
    <div class="max-w-7xl mx-auto mt-4 px-4 sm:px-6 lg:px-8">
        <div class="rounded-lg bg-red-50 p-4 border border-red-200">
            <p class="text-red-800 text-sm">${error}</p>
        </div>
    </div>
    @endif

    <main class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        <h2 class="text-2xl font-bold text-gray-900 mb-6">Welcome, ${user.getFullName()}!</h2>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
                <p class="text-sm text-gray-500 uppercase tracking-wide">Balance</p>
                <p class="text-3xl font-bold text-indigo-600 mt-1" id="balance-display">$${"%.2f".formatted(user.getBalance())}</p>
            </div>
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
                <p class="text-sm text-gray-500 uppercase tracking-wide">Total Payments</p>
                <p class="text-3xl font-bold text-gray-900 mt-1">${data.totalPayments()}</p>
            </div>
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
                <p class="text-sm text-gray-500 uppercase tracking-wide">Active Subscriptions</p>
                <p class="text-3xl font-bold text-gray-900 mt-1">${data.activeSubscriptions()}</p>
            </div>
        </div>

        <div class="bg-white rounded-xl shadow-sm border border-gray-200">
            <div class="px-6 py-4 border-b border-gray-200">
                <h3 class="text-lg font-semibold text-gray-900">Recent Activity</h3>
            </div>
            <div class="overflow-x-auto">
                @if(data.recentPayments().isEmpty())
                <div class="p-6 text-center text-gray-500">
                    <p>No payments yet.</p>
                    <a href="/payments/send" class="mt-3 inline-block px-4 py-2 bg-indigo-600 text-white text-sm rounded-lg hover:bg-indigo-700">Send Your First Payment</a>
                </div>
                @else
                <table class="w-full">
                    <thead class="bg-gray-50">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Date</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Amount</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Description</th>
                        </tr>
                    </thead>
                    <tbody id="payment-rows">
                        @for(var payment : data.recentPayments())
                        <tr class="border-b border-gray-100 hover:bg-gray-50">
                            <td class="px-6 py-3 text-sm text-gray-600">${payment.getCreatedAt().toString().substring(0, 16).replace("T", " ")}</td>
                            <td class="px-6 py-3 text-sm font-medium">$${"%.2f".formatted(payment.getAmount())}</td>
                            <td class="px-6 py-3">
                                <span class="px-2 py-1 text-xs rounded-full ${payment.getStatus().name().equals("SUCCEEDED") ? "text-green-700 bg-green-50" : "text-red-700 bg-red-50"}">${payment.getStatus()}</span>
                            </td>
                            <td class="px-6 py-3 text-sm text-gray-600">${payment.getDescription() != null ? payment.getDescription() : ""}</td>
                        </tr>
                        @endfor
                    </tbody>
                </table>
                @endif
            </div>
            <div class="px-6 py-3 border-t border-gray-200 bg-gray-50 text-right">
                <a href="/payments/history" class="text-sm text-indigo-600 hover:text-indigo-500 font-medium">View All Payments &rarr;</a>
            </div>
        </div>

        @if(!data.subscriptions().isEmpty())
        <div class="bg-white rounded-xl shadow-sm border border-gray-200 mt-8">
            <div class="px-6 py-4 border-b border-gray-200">
                <h3 class="text-lg font-semibold text-gray-900">Active Subscriptions</h3>
            </div>
            <div class="overflow-x-auto">
                <table class="w-full">
                    <thead class="bg-gray-50">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Amount</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Interval</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Next Billing</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        @for(var sub : data.subscriptions())
                        <tr class="border-b border-gray-100">
                            <td class="px-6 py-3 text-sm font-medium">$${"%.2f".formatted(sub.getAmount())}</td>
                            <td class="px-6 py-3 text-sm text-gray-600">${sub.getInterval().name()}</td>
                            <td class="px-6 py-3 text-sm text-gray-600">${sub.getNextBillingDate().toString().substring(0, 10)}</td>
                            <td class="px-6 py-3"><span class="px-2 py-1 text-xs rounded-full text-green-700 bg-green-50">${sub.getStatus()}</span></td>
                        </tr>
                        @endfor
                    </tbody>
                </table>
            </div>
        </div>
        @endif
    </main>

    <footer class="border-t border-gray-200 mt-12">
        <div class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
            <p class="text-center text-xs text-gray-400">PulsePay &mdash; Demo Payment Application</p>
        </div>
    </footer>
</body>
</html>
