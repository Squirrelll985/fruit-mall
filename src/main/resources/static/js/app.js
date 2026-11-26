/* ==========================================================
   果然鲜水果商城 公共脚本
   页面交互统一走 /api 下的接口，返回结构为 {code,msg,data}
   ========================================================== */
(function (window, document) {
    'use strict';

    /* ---------------- 基础工具 ---------------- */
    function toast(message, isError) {
        var wrap = document.querySelector('.toast-wrap');
        if (!wrap) {
            wrap = document.createElement('div');
            wrap.className = 'toast-wrap';
            document.body.appendChild(wrap);
        }
        var box = document.createElement('div');
        box.className = 'toast' + (isError ? ' error' : '');
        box.textContent = message;
        wrap.appendChild(box);
        setTimeout(function () {
            box.style.opacity = '0';
            box.style.transition = 'opacity .25s';
            setTimeout(function () {
                wrap.removeChild(box);
            }, 260);
        }, 2200);
    }

    /** 统一请求：默认按 JSON 收发，4010 交给调用方跳登录 */
    function request(url, options) {
        options = options || {};
        var config = {
            method: options.method || 'GET',
            headers: {},
            credentials: 'same-origin'
        };
        if (options.body !== undefined) {
            config.headers['Content-Type'] = 'application/json;charset=UTF-8';
            config.body = JSON.stringify(options.body);
        }
        return fetch(url, config).then(function (response) {
            if (response.status === 404) {
                throw new Error('接口不存在');
            }
            return response.json();
        }).then(function (result) {
            if (result.code === 4010) {
                toast('登录状态已失效，正在跳转登录页');
                setTimeout(function () {
                    location.href = '/login?redirect=' + encodeURIComponent(location.pathname + location.search);
                }, 700);
                throw new Error(result.msg);
            }
            if (result.code !== 0) {
                throw new Error(result.msg || '操作失败');
            }
            return result.data;
        });
    }

    /** 带确认的接口调用，用于删除、取消这类不可逆操作 */
    function confirmThen(message, action) {
        if (window.confirm(message)) {
            action();
        }
    }

    function refreshBadge(count) {
        var badge = document.querySelector('.cart-badge');
        if (!badge) {
            return;
        }
        badge.textContent = count;
        if (count > 0) {
            badge.style.display = '';
        }
    }

    /* ---------------- 购物车 ---------------- */
    function addToCart(productId, quantity, button) {
        if (button) {
            button.disabled = true;
        }
        request('/api/cart', {method: 'POST', body: {productId: productId, quantity: quantity}})
            .then(function (data) {
                refreshBadge(data.cartCount);
                toast('已加入购物车');
            })
            .catch(function (error) {
                toast(error.message, true);
            })
            .finally(function () {
                if (button) {
                    button.disabled = false;
                }
            });
    }

    function bindAddCart() {
        document.addEventListener('click', function (event) {
            var button = event.target.closest('[data-add-cart]');
            if (!button) {
                return;
            }
            event.preventDefault();
            var qtyInput = document.querySelector('[data-qty-input]');
            var quantity = qtyInput ? parseInt(qtyInput.value, 10) || 1 : 1;
            addToCart(button.getAttribute('data-add-cart'), quantity, button);
        });
    }

    /* ---------------- 数量步进器 ---------------- */
    function bindQtyStepper() {
        document.addEventListener('click', function (event) {
            var button = event.target.closest('[data-step]');
            if (!button) {
                return;
            }
            var box = button.closest('.qty');
            var input = box.querySelector('input');
            var current = parseInt(input.value, 10) || 1;
            var max = parseInt(input.getAttribute('max'), 10) || 99;
            var next = current + parseInt(button.getAttribute('data-step'), 10);
            input.value = Math.min(Math.max(next, 1), max);
            input.dispatchEvent(new Event('change', {bubbles: true}));
        });
    }

    /* ---------------- 购物车页 ---------------- */
    function bindCartPage() {
        var table = document.querySelector('[data-cart-table]');
        if (!table) {
            return;
        }
        table.addEventListener('change', function (event) {
            var input = event.target.closest('[data-cart-qty]');
            if (!input) {
                return;
            }
            var id = input.getAttribute('data-cart-qty');
            var quantity = parseInt(input.value, 10) || 1;
            request('/api/cart/' + id + '?quantity=' + quantity, {method: 'PUT'})
                .then(function (data) {
                    refreshBadge(data.cartCount);
                    location.reload();
                })
                .catch(function (error) {
                    toast(error.message, true);
                });
        });

        table.addEventListener('click', function (event) {
            var button = event.target.closest('[data-cart-remove]');
            if (!button) {
                return;
            }
            var id = button.getAttribute('data-cart-remove');
            confirmThen('确定把这件商品从购物车移除？', function () {
                request('/api/cart/' + id, {method: 'DELETE'})
                    .then(function (data) {
                        refreshBadge(data.cartCount);
                        location.reload();
                    })
                    .catch(function (error) {
                        toast(error.message, true);
                    });
            });
        });
    }

    /* ---------------- 订单操作 ---------------- */
    function bindOrderActions() {
        document.addEventListener('click', function (event) {
            var button = event.target.closest('[data-order-action]');
            if (!button) {
                return;
            }
            var action = button.getAttribute('data-order-action');
            var id = button.getAttribute('data-order-id');
            var tips = {
                pay: '当前为演示环境，确认模拟支付该订单？',
                cancel: '取消后库存会退回，确定取消该订单？',
                confirm: '确认已经收到货了吗？'
            };
            var run = function () {
                button.disabled = true;
                request('/api/orders/' + id + '/' + action, {method: 'POST'})
                    .then(function () {
                        toast('操作成功');
                        setTimeout(function () {
                            location.reload();
                        }, 500);
                    })
                    .catch(function (error) {
                        button.disabled = false;
                        toast(error.message, true);
                    });
            };
            if (tips[action]) {
                confirmThen(tips[action], run);
            } else {
                run();
            }
        });
    }

    /* ---------------- 结算页 ---------------- */
    function bindConfirmPage() {
        var form = document.querySelector('[data-order-form]');
        if (!form) {
            return;
        }
        form.addEventListener('submit', function (event) {
            event.preventDefault();
            var button = form.querySelector('button[type=submit]');
            var payload = {
                receiverName: form.querySelector('[name=receiverName]').value.trim(),
                receiverPhone: form.querySelector('[name=receiverPhone]').value.trim(),
                receiverAddress: form.querySelector('[name=receiverAddress]').value.trim(),
                remark: form.querySelector('[name=remark]').value.trim()
            };
            if (!payload.receiverName || !payload.receiverPhone || !payload.receiverAddress) {
                toast('收货人、电话和地址都要填', true);
                return;
            }
            button.disabled = true;
            request('/api/orders', {method: 'POST', body: payload})
                .then(function (data) {
                    toast('下单成功，共生成 ' + data.orderIds.length + ' 张订单');
                    setTimeout(function () {
                        location.href = data.redirect;
                    }, 600);
                })
                .catch(function (error) {
                    button.disabled = false;
                    toast(error.message, true);
                });
        });

        document.querySelectorAll('[data-address]').forEach(function (card) {
            card.addEventListener('click', function () {
                document.querySelectorAll('[data-address]').forEach(function (item) {
                    item.classList.remove('on');
                });
                card.classList.add('on');
                form.querySelector('[name=receiverName]').value = card.getAttribute('data-receiver');
                form.querySelector('[name=receiverPhone]').value = card.getAttribute('data-phone');
                form.querySelector('[name=receiverAddress]').value =
                    card.getAttribute('data-region') + ' ' + card.getAttribute('data-detail');
            });
        });
    }

    /* ---------------- 登录 / 注册 ---------------- */
    function bindAuthPage() {
        var loginForm = document.querySelector('[data-login-form]');
        if (loginForm) {
            loginForm.addEventListener('submit', function (event) {
                event.preventDefault();
                var error = document.querySelector('.form-error');
                error.textContent = '';
                var button = loginForm.querySelector('button[type=submit]');
                button.disabled = true;
                request('/api/auth/login', {
                    method: 'POST',
                    body: {
                        username: loginForm.querySelector('[name=username]').value.trim(),
                        password: loginForm.querySelector('[name=password]').value
                    }
                }).then(function (data) {
                    var redirect = new URLSearchParams(location.search).get('redirect');
                    location.href = redirect || data.redirect;
                }).catch(function (e) {
                    error.textContent = e.message;
                    button.disabled = false;
                });
            });
        }

        var registerForm = document.querySelector('[data-register-form]');
        if (registerForm) {
            registerForm.addEventListener('submit', function (event) {
                event.preventDefault();
                var error = document.querySelector('.form-error');
                error.textContent = '';
                var button = registerForm.querySelector('button[type=submit]');
                button.disabled = true;
                request('/api/auth/register', {
                    method: 'POST',
                    body: {
                        username: registerForm.querySelector('[name=username]').value.trim(),
                        password: registerForm.querySelector('[name=password]').value,
                        confirmPassword: registerForm.querySelector('[name=confirmPassword]').value,
                        realName: registerForm.querySelector('[name=realName]').value.trim(),
                        phone: registerForm.querySelector('[name=phone]').value.trim()
                    }
                }).then(function () {
                    toast('注册成功，正在进入商城');
                    setTimeout(function () {
                        location.href = '/';
                    }, 600);
                }).catch(function (e) {
                    error.textContent = e.message;
                    button.disabled = false;
                });
            });
        }
    }

    /* ---------------- 商家端 ---------------- */
    function bindMerchantPage() {
        document.addEventListener('click', function (event) {
            var shelfBtn = event.target.closest('[data-shelf]');
            if (shelfBtn) {
                var id = shelfBtn.getAttribute('data-shelf');
                var status = shelfBtn.getAttribute('data-status');
                request('/api/merchant/products/' + id + '/shelf?shelfStatus=' + status, {method: 'PUT'})
                    .then(function () {
                        toast(status === 1 ? '商品已上架' : '商品已下架');
                        setTimeout(function () {
                            location.reload();
                        }, 500);
                    })
                    .catch(function (error) {
                        toast(error.message, true);
                    });
                return;
            }

            var shipBtn = event.target.closest('[data-ship]');
            if (shipBtn) {
                var orderId = shipBtn.getAttribute('data-ship');
                confirmThen('确认该订单已经发出？', function () {
                    request('/api/merchant/orders/' + orderId + '/ship', {method: 'POST'})
                        .then(function () {
                            toast('发货成功');
                            setTimeout(function () {
                                location.reload();
                            }, 500);
                        })
                        .catch(function (error) {
                            toast(error.message, true);
                        });
                });
            }
        });

        var form = document.querySelector('[data-product-form]');
        if (form) {
            var upload = form.querySelector('[data-upload]');
            upload.addEventListener('change', function () {
                var file = upload.files[0];
                if (!file) {
                    return;
                }
                var data = new FormData();
                data.append('file', file);
                fetch('/api/merchant/upload', {method: 'POST', body: data})
                    .then(function (response) {
                        return response.json();
                    })
                    .then(function (result) {
                        if (result.code !== 0) {
                            throw new Error(result.msg);
                        }
                        form.querySelector('[name=coverImage]').value = result.data.url;
                        var preview = form.querySelector('[data-cover-preview]');
                        preview.src = result.data.url;
                        preview.style.display = '';
                        toast('图片上传成功');
                    })
                    .catch(function (error) {
                        toast(error.message, true);
                    });
            });

            form.addEventListener('submit', function (event) {
                event.preventDefault();
                var id = form.getAttribute('data-id');
                var payload = {
                    categoryId: parseInt(form.querySelector('[name=categoryId]').value, 10) || null,
                    name: form.querySelector('[name=name]').value.trim(),
                    subtitle: form.querySelector('[name=subtitle]').value.trim(),
                    price: form.querySelector('[name=price]').value,
                    originalPrice: form.querySelector('[name=originalPrice]').value || null,
                    unit: form.querySelector('[name=unit]').value.trim(),
                    stock: parseInt(form.querySelector('[name=stock]').value, 10) || 0,
                    origin: form.querySelector('[name=origin]').value.trim(),
                    description: form.querySelector('[name=description]').value.trim(),
                    coverImage: form.querySelector('[name=coverImage]').value
                };
                var request2 = id
                    ? request('/api/merchant/products/' + id, {method: 'PUT', body: payload})
                    : request('/api/merchant/products', {method: 'POST', body: payload});
                var button = form.querySelector('button[type=submit]');
                button.disabled = true;
                request2.then(function () {
                    toast('保存成功');
                    setTimeout(function () {
                        location.href = '/merchant/products';
                    }, 600);
                }).catch(function (error) {
                    button.disabled = false;
                    toast(error.message, true);
                });
            });
        }
    }

    /* ---------------- 管理端 ---------------- */
    function bindAdminPage() {
        document.addEventListener('click', function (event) {
            var statusBtn = event.target.closest('[data-user-status]');
            if (statusBtn) {
                var id = statusBtn.getAttribute('data-user-id');
                var status = statusBtn.getAttribute('data-user-status');
                request('/api/admin/users/' + id + '/status?status=' + status, {method: 'PUT'})
                    .then(function () {
                        toast('账号状态已更新');
                        setTimeout(function () {
                            location.reload();
                        }, 500);
                    })
                    .catch(function (error) {
                        toast(error.message, true);
                    });
                return;
            }

            var delBtn = event.target.closest('[data-del-category]');
            if (delBtn) {
                var cid = delBtn.getAttribute('data-del-category');
                confirmThen('删除后不可恢复，确定删除该分类？', function () {
                    request('/api/admin/categories/' + cid, {method: 'DELETE'})
                        .then(function () {
                            toast('分类已删除');
                            setTimeout(function () {
                                location.reload();
                            }, 500);
                        })
                        .catch(function (error) {
                            toast(error.message, true);
                        });
                });
                return;
            }

            var editBtn = event.target.closest('[data-edit-category]');
            if (editBtn) {
                openCategoryModal({
                    id: editBtn.getAttribute('data-edit-category'),
                    name: editBtn.getAttribute('data-cname'),
                    sortNo: editBtn.getAttribute('data-csort'),
                    icon: editBtn.getAttribute('data-cicon'),
                    status: parseInt(editBtn.getAttribute('data-cstatus'), 10)
                });
            }
        });

        var addBtn = document.querySelector('[data-add-category]');
        if (addBtn) {
            addBtn.addEventListener('click', function () {
                openCategoryModal({id: null, name: '', sortNo: 99, icon: '', status: 1});
            });
        }

        document.querySelectorAll('[data-close-modal]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                btn.closest('.modal-mask').classList.remove('show');
            });
        });

        var saveBtn = document.querySelector('[data-save-category]');
        if (saveBtn) {
            saveBtn.addEventListener('click', function () {
                var mask = saveBtn.closest('.modal-mask');
                var id = mask.getAttribute('data-editing');
                var payload = {
                    name: mask.querySelector('[name=name]').value.trim(),
                    sortNo: parseInt(mask.querySelector('[name=sortNo]').value, 10) || 99,
                    status: parseInt(mask.querySelector('[name=status]').value, 10),
                    icon: mask.querySelector('[name=icon]').value.trim()
                };
                if (!payload.name) {
                    toast('分类名称不能为空', true);
                    return;
                }
                var req = id
                    ? request('/api/admin/categories/' + id, {method: 'PUT', body: payload})
                    : request('/api/admin/categories', {method: 'POST', body: payload});
                req.then(function () {
                    toast('保存成功');
                    setTimeout(function () {
                        location.reload();
                    }, 500);
                }).catch(function (error) {
                    toast(error.message, true);
                });
            });
        }
    }

    function openCategoryModal(category) {
        var mask = document.querySelector('#category-modal');
        if (!mask) {
            return;
        }
        mask.setAttribute('data-editing', category.id || '');
        mask.querySelector('[name=name]').value = category.name || '';
        mask.querySelector('[name=sortNo]').value = category.sortNo || 99;
        mask.querySelector('[name=icon]').value = category.icon || '';
        mask.querySelector('[name=status]').value = category.status === 0 ? '0' : '1';
        mask.querySelector('h3').textContent = category.id ? '编辑分类' : '新增分类';
        mask.classList.add('show');
    }

    /* ---------------- 退出登录 ---------------- */
    function bindLogout() {
        document.addEventListener('click', function (event) {
            if (!event.target.closest('[data-logout]')) {
                return;
            }
            request('/api/auth/logout', {method: 'POST'})
                .then(function () {
                    location.href = '/';
                })
                .catch(function () {
                    location.href = '/';
                });
        });
    }

    /* ---------------- 初始化 ---------------- */
    document.addEventListener('DOMContentLoaded', function () {
        bindAddCart();
        bindQtyStepper();
        bindCartPage();
        bindOrderActions();
        bindConfirmPage();
        bindAuthPage();
        bindMerchantPage();
        bindAdminPage();
        bindLogout();
    });

    window.Mall = {
        toast: toast,
        request: request
    };
})(window, document);
