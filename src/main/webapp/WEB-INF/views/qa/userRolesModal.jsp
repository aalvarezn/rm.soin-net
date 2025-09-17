<!-- Modal para Asignar Roles QA -->
<div id="userRolesModal" class="fixed inset-0 z-50 hidden overflow-y-auto" aria-labelledby="modal-title" role="dialog" aria-modal="true">
    <div class="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
        <div id="modalBackdrop" class="fixed inset-0 bg-gray-500 bg-opacity-75 dark:bg-gray-900 dark:bg-opacity-80 transition-opacity backdrop-enter" aria-hidden="true"></div>
        
        <span class="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
        
        <div id="modalPanel" class="relative inline-block align-bottom bg-white dark:bg-gray-800 rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-2xl sm:w-full modal-enter">
            <!-- Header -->
            <div class="bg-white dark:bg-gray-800 px-6 py-4 border-b border-gray-200 dark:border-gray-700">
                <div class="flex items-center justify-between">
                    <div>
                        <h3 class="text-lg font-semibold text-gray-900 dark:text-white" id="modal-title">
                            Asignar Roles QA
                        </h3>
                        <p class="text-sm text-gray-500 dark:text-gray-400 mt-1" id="user-info">
                            Usuario: <span id="username-display"></span>
                        </p>
                    </div>
                    <button type="button" onclick="closeUserRolesModal()" 
                        class="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors focus:outline-none focus:ring-2 focus:ring-gray-500 rounded-md p-1">
                        <i class="fas fa-times text-xl"></i>
                    </button>
                </div>
            </div>

            <!-- Body -->
            <div class="bg-white dark:bg-gray-800 px-6 py-4 max-h-96 overflow-y-auto">
                <form id="userRolesForm">
                    <input type="hidden" id="selectedUserId" name="userId" value="">
                    
                    <!-- Roles disponibles -->
                    <div class="space-y-3" id="rolesContainer">
                        <!-- Los roles se cargarán dinámicamente aquí -->
                    </div>
                </form>
            </div>

            <!-- Footer -->
            <div class="bg-gray-50 dark:bg-gray-700/50 px-6 py-4 border-t border-gray-200 dark:border-gray-600">
                <div class="flex justify-end gap-3">
                    <button type="button" onclick="closeUserRolesModal()" 
                        class="px-4 py-2 text-sm font-medium text-gray-700 dark:text-gray-300 bg-white dark:bg-gray-600 border border-gray-300 dark:border-gray-500 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-500 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 transition-colors">
                        Cancelar
                    </button>
                    <button type="button" onclick="saveUserRoles()" 
                        class="px-4 py-2 text-sm font-medium text-white bg-primary-600 hover:bg-primary-700 dark:bg-primary-600 dark:hover:bg-primary-700 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 transition-colors inline-flex items-center gap-2">
                        <i class="fas fa-save"></i>
                        Guardar Roles
                    </button>
                </div>
            </div>
        </div>
    </div>
</div>