/* ==========================================================================
   Inventory and Stock Management System - Client-Side Interactivity & Validation
   ========================================================================== */

document.addEventListener('DOMContentLoaded', () => {
    initBootstrapValidation();
    initDeleteConfirmationModals();
    initProductDetailsModal();
    initSupplierDetailsAndEditModals();
    initStockManagementPreview();
});

/**
 * Enables Bootstrap 5 client-side form validation feedback.
 */
function initBootstrapValidation() {
    const forms = document.querySelectorAll('.needs-validation');
    forms.forEach((form) => {
        form.addEventListener('submit', (event) => {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });
}

/**
 * Populates reusable delete confirmation modal action URL and label.
 */
function initDeleteConfirmationModals() {
    const deleteModal = document.getElementById('confirmDeleteModal');
    if (!deleteModal) {
        return;
    }

    deleteModal.addEventListener('show.bs.modal', (event) => {
        const trigger = event.relatedTarget;
        if (!trigger) {
            return;
        }
        const actionUrl = trigger.getAttribute('data-delete-url');
        const itemName = trigger.getAttribute('data-item-name') || 'this record';

        const form = document.getElementById('confirmDeleteForm');
        const label = document.getElementById('confirmDeleteItemName');
        if (form && actionUrl) {
            form.setAttribute('action', actionUrl);
        }
        if (label) {
            label.textContent = itemName;
        }
    });
}

/**
 * Fetches live product details from MySQL via /api/products/{id} and populates modal.
 */
function initProductDetailsModal() {
    const modalEl = document.getElementById('productDetailModal');
    if (!modalEl) {
        return;
    }

    const currency = modalEl.getAttribute('data-currency') || '₹';

    document.querySelectorAll('.btn-view-product').forEach((button) => {
        button.addEventListener('click', async () => {
            const productId = button.getAttribute('data-product-id');
            if (!productId) {
                return;
            }

            try {
                const response = await fetch(`/api/products/${productId}`, {
                    headers: { 'Accept': 'application/json' }
                });
                if (!response.ok) {
                    throw new Error('Unable to fetch product details.');
                }
                const data = await response.json();

                setText('detailProductCode', data.productCode);
                setText('detailProductName', data.name);
                setText('detailCategory', data.category);
                setText('detailDescription', data.description);
                setText('detailPurchasePrice', `${currency}${formatMoney(data.purchasePrice)}`);
                setText('detailSellingPrice', `${currency}${formatMoney(data.sellingPrice)}`);
                setText('detailAvailableQty', `${data.availableQuantity} units`);
                setText('detailMinStock', `${data.minimumStockLevel} units`);
                setText('detailExpiryDate', data.expiryDate
                    ? new Date(`${data.expiryDate}T00:00:00`).toLocaleDateString()
                    : 'Not tracked');
                setText('detailInventoryValue', `${currency}${formatMoney(data.inventoryValue)}`);
                setText('detailSupplierName', data.supplierName || '-');
                setText('detailSupplierContact', `${data.supplierPhone || ''} | ${data.supplierEmail || ''}`);
                setText('detailUpdatedAt', data.updatedAt || '-');

                const statusBadge = document.getElementById('detailStockStatus');
                if (statusBadge) {
                    if (data.lowStock) {
                        statusBadge.className = 'badge badge-stock-low';
                        statusBadge.textContent = 'Low Stock Warning';
                    } else {
                        statusBadge.className = 'badge badge-stock-ok';
                        statusBadge.textContent = 'In Stock (Healthy)';
                    }
                }

                const editLink = document.getElementById('detailEditLink');
                if (editLink) {
                    editLink.setAttribute('href', `/products/edit/${data.id}`);
                }

                bootstrap.Modal.getOrCreateInstance(modalEl).show();
            } catch (err) {
                alert(err.message || 'Failed to load product details.');
            }
        });
    });
}

/**
 * Handles Supplier Details modal (AJAX fetch) and Edit Supplier modal population.
 */
function initSupplierDetailsAndEditModals() {
    const detailModalEl = document.getElementById('supplierDetailModal');
    if (detailModalEl) {
        document.querySelectorAll('.btn-view-supplier').forEach((button) => {
            button.addEventListener('click', async () => {
                const supplierId = button.getAttribute('data-supplier-id');
                if (!supplierId) {
                    return;
                }

                try {
                    const response = await fetch(`/api/suppliers/${supplierId}`, {
                        headers: { 'Accept': 'application/json' }
                    });
                    if (!response.ok) {
                        throw new Error('Unable to fetch supplier details.');
                    }
                    const data = await response.json();

                    setText('supplierDetailName', data.name);
                    setText('supplierDetailPhone', data.phone);
                    setText('supplierDetailEmail', data.email);
                    setText('supplierDetailAddress', data.address);
                    setText('supplierDetailCreatedAt', data.createdAt);
                    setText('supplierDetailProductCount', `${data.productCount} product(s)`);

                    const listEl = document.getElementById('supplierDetailProductList');
                    if (listEl) {
                        listEl.innerHTML = '';
                        if (data.suppliedProducts && data.suppliedProducts.length > 0) {
                            data.suppliedProducts.forEach((item) => {
                                const li = document.createElement('li');
                                li.className = 'list-group-item px-0 py-1 border-0 small';
                                li.innerHTML = `<i class="bi bi-box-seam text-primary me-2"></i>`;
                                li.appendChild(document.createTextNode(item));
                                listEl.appendChild(li);
                            });
                        } else {
                            const li = document.createElement('li');
                            li.className = 'list-group-item px-0 py-1 border-0 small text-muted';
                            li.textContent = 'No products linked to this supplier yet.';
                            listEl.appendChild(li);
                        }
                    }

                    bootstrap.Modal.getOrCreateInstance(detailModalEl).show();
                } catch (err) {
                    alert(err.message || 'Failed to load supplier details.');
                }
            });
        });
    }

    const editModalEl = document.getElementById('editSupplierModal');
    if (editModalEl) {
        document.querySelectorAll('.btn-edit-supplier').forEach((button) => {
            button.addEventListener('click', () => {
                const id = button.getAttribute('data-id');
                const name = button.getAttribute('data-name') || '';
                const phone = button.getAttribute('data-phone') || '';
                const email = button.getAttribute('data-email') || '';
                const address = button.getAttribute('data-address') || '';

                const form = document.getElementById('editSupplierForm');
                if (form) {
                    form.setAttribute('action', `/suppliers/update/${id}`);
                }
                setValue('editSupplierName', name);
                setValue('editSupplierPhone', phone);
                setValue('editSupplierEmail', email);
                setValue('editSupplierAddress', address);

                bootstrap.Modal.getOrCreateInstance(editModalEl).show();
            });
        });
    }
}

/**
 * Live available-stock preview and Stock OUT guard on stock-management.html.
 */
function initStockManagementPreview() {
    const productSelect = document.getElementById('stockProductSelect');
    const quantityInput = document.getElementById('stockQuantityInput');
    const typeRadios = document.querySelectorAll('input[name="transactionType"]');
    const previewCard = document.getElementById('stockLivePreview');
    const warningBox = document.getElementById('stockInsufficientAlert');
    const submitBtn = document.getElementById('stockSubmitBtn');

    if (!productSelect || !quantityInput || !previewCard) {
        return;
    }

    const updatePreview = () => {
        const selectedOption = productSelect.options[productSelect.selectedIndex];
        if (!selectedOption || !selectedOption.value) {
            previewCard.classList.add('d-none');
            if (warningBox) warningBox.classList.add('d-none');
            if (submitBtn) submitBtn.disabled = false;
            return;
        }

        const available = parseInt(selectedOption.getAttribute('data-available') || '0', 10);
        const minLevel = parseInt(selectedOption.getAttribute('data-min') || '0', 10);
        const code = selectedOption.getAttribute('data-code') || '';
        const qty = parseInt(quantityInput.value || '0', 10);

        let selectedType = 'IN';
        typeRadios.forEach((radio) => {
            if (radio.checked) {
                selectedType = radio.value;
            }
        });

        previewCard.classList.remove('d-none');
        setText('previewProductCode', code);
        setText('previewAvailableQty', `${available} units`);
        setText('previewMinLevel', `${minLevel} units`);

        const projected = selectedType === 'OUT' ? available - (isNaN(qty) ? 0 : qty) : available + (isNaN(qty) ? 0 : qty);
        const projectedEl = document.getElementById('previewProjectedQty');
        if (projectedEl) {
            projectedEl.textContent = `${projected} units`;
            projectedEl.className = projected <= minLevel ? 'fw-bold text-danger' : 'fw-bold text-success';
        }

        const insufficient = selectedType === 'OUT' && !isNaN(qty) && qty > available;
        if (warningBox) {
            warningBox.classList.toggle('d-none', !insufficient);
        }
        if (submitBtn) {
            submitBtn.disabled = insufficient;
        }
    };

    productSelect.addEventListener('change', updatePreview);
    quantityInput.addEventListener('input', updatePreview);
    typeRadios.forEach((radio) => radio.addEventListener('change', updatePreview));
    updatePreview();
}

function setText(id, value) {
    const el = document.getElementById(id);
    if (el) {
        el.textContent = value ?? '-';
    }
}

function setValue(id, value) {
    const el = document.getElementById(id);
    if (el) {
        el.value = value ?? '';
    }
}

function formatMoney(val) {
    const num = Number(val || 0);
    return num.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}
