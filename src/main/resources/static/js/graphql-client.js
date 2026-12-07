function graphqlRequest(query, variables) {
    return $.ajax({
        url: '/graphql',
        type: 'POST',
        contentType: 'application/json; charset=utf-8',
        dataType: 'json',
        data: JSON.stringify({ query: query, variables: variables || {} })
    }).then(function (res) {
        if (res.errors && res.errors.length > 0) {
            return $.Deferred().reject(res.errors[0].message || 'GraphQL error').promise();
        }
        return res.data;
    }, function (xhr) {
        var msg = (xhr && xhr.responseJSON && xhr.responseJSON.errors && xhr.responseJSON.errors[0].message)
            || 'Lỗi kết nối máy chủ GraphQL';
        return $.Deferred().reject(msg).promise();
    });
}

function escapeHtml(text) {
    if (text === null || text === undefined) return '';
    return String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}

function formatPrice(value) {
    return Number(value || 0).toLocaleString('vi-VN') + ' ₫';
}

function showAlert(containerSelector, message, type) {
    var html = '<div class="alert alert-' + (type || 'info') + ' alert-dismissible fade show" role="alert">'
        + escapeHtml(message)
        + '<button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>';
    $(containerSelector).html(html);
}

function renderPagination(containerSelector, currentPage, totalPages, onPageChange) {
    var $ul = $(containerSelector);
    $ul.empty();
    if (totalPages <= 1) return;

    var prevDisabled = currentPage <= 0 ? ' disabled' : '';
    $ul.append('<li class="page-item' + prevDisabled + '"><a class="page-link" href="#" data-page="' + (currentPage - 1) + '">Trước</a></li>');

    for (var i = 0; i < totalPages; i++) {
        var active = i === currentPage ? ' active' : '';
        $ul.append('<li class="page-item' + active + '"><a class="page-link" href="#" data-page="' + i + '">' + (i + 1) + '</a></li>');
    }

    var nextDisabled = currentPage >= totalPages - 1 ? ' disabled' : '';
    $ul.append('<li class="page-item' + nextDisabled + '"><a class="page-link" href="#" data-page="' + (currentPage + 1) + '">Sau</a></li>');

    $ul.off('click', 'a.page-link').on('click', 'a.page-link', function (e) {
        e.preventDefault();
        var target = parseInt($(this).data('page'), 10);
        if (!isNaN(target) && target >= 0 && target < totalPages && target !== currentPage) {
            onPageChange(target);
        }
    });
}
