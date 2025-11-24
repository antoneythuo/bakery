package com.example.app.api;

public class ApiEndpoints {
    // NOTE: 10.0.2.2 is the localhost for Android Emulator
    // If testing on real device, use your machine's IP address
    private static final String ROOT_URL = "http://192.168.100.168/php_api/";

    public static final String URL_REGISTER = ROOT_URL + "register.php";
    public static final String URL_LOGIN = ROOT_URL + "login.php";
    public static final String URL_DASHBOARD = ROOT_URL + "dashboard_data.php";
    public static final String URL_ADD_CATEGORY = ROOT_URL + "add_category.php";
    public static final String URL_GET_CATEGORIES = ROOT_URL + "get_categories.php";
    public static final String URL_UPDATE_CATEGORY = ROOT_URL + "update_category.php";
    public static final String URL_DELETE_CATEGORY = ROOT_URL + "delete_category.php";
    public static final String URL_ADD_INGREDIENT = ROOT_URL + "add_ingredient.php";
    public static final String URL_GET_INGREDIENTS = ROOT_URL + "get_ingredients.php";
    public static final String URL_UPDATE_INGREDIENT = ROOT_URL + "update_ingredient.php";
    public static final String URL_CREATE_RECIPE = ROOT_URL + "create_recipe.php";
    public static final String URL_GET_RECIPES = ROOT_URL + "get_recipes.php";
    public static final String URL_GET_SALES_REPORT = ROOT_URL + "get_sales_report.php";
    public static final String URL_GET_REPORT_FILTERS = ROOT_URL + "get_report_filters.php";
    public static final String URL_GET_RECIPE_DETAIL = ROOT_URL + "get_recipe.php";
    public static final String URL_UPDATE_RECIPE = ROOT_URL + "update_recipe.php";
    public static final String URL_GET_PACKETS_OVERVIEW = ROOT_URL + "get_packets_overview.php";
    public static final String URL_ADD_PACKETS = ROOT_URL + "add_packets.php";
    public static final String URL_SET_PACKETS = ROOT_URL + "set_packets.php";
    public static final String URL_REMOVE_PACKETS = ROOT_URL + "remove_packets.php";
    public static final String URL_GET_CUSTOMERS = ROOT_URL + "get_customers.php";
    public static final String URL_ADD_CUSTOMER = ROOT_URL + "add_customer.php";
    public static final String URL_GET_RECIPES_WITH_PACKETS = ROOT_URL + "get_recipes_with_packets.php";
    public static final String URL_LOG_SALE = ROOT_URL + "log_sale.php";
    public static final String URL_GET_DEBTS_OVERVIEW = ROOT_URL + "get_debts_overview.php";
    public static final String URL_GET_CUSTOMER_DEBTS = ROOT_URL + "get_customer_debts.php";
    public static final String URL_POST_DEBT_PAYMENT = ROOT_URL + "post_debt_payment.php";
    public static final String URL_GET_PAYMENT_HISTORY = ROOT_URL + "get_payment_history.php";
    public static final String URL_UPDATE_CUSTOMER = ROOT_URL + "update_customer.php";
    public static final String URL_GET_CUSTOMER_PAYMENTS = ROOT_URL + "get_customer_payments.php";
    public static final String URL_DELETE_SALE = ROOT_URL + "delete_sale.php";

}
