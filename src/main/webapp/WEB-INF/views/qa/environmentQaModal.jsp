<!-- Modal Tailwind para Agregar/Editar Ambiente -->
<div id="environmentQaModal" class="fixed inset-0 z-50 hidden overflow-y-auto" aria-labelledby="modal-title" role="dialog" aria-modal="true">
    <!-- Backdrop -->
    <div class="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
        <div id="modalBackdrop" class="fixed inset-0 bg-gray-500 bg-opacity-75 dark:bg-gray-900 dark:bg-opacity-80 transition-opacity backdrop-enter" aria-hidden="true"></div>

        <!-- Centrar modal -->
        <span class="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>

        <!-- Panel del modal -->
        <div id="modalPanel" class="relative inline-block align-bottom bg-white dark:bg-gray-800 rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full modal-enter">
            <!-- Header del modal -->
            <div class="bg-white dark:bg-gray-800 px-6 py-4 border-b border-gray-200 dark:border-gray-700">
                <div class="flex items-center justify-between">
                    <h3 class="text-lg font-semibold text-gray-900 dark:text-white" id="modal-title">
                        Nuevo Ambiente
                    </h3>
                    <button type="button" onclick="closeEnvironmentQa()" 
                        class="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors focus:outline-none focus:ring-2 focus:ring-gray-500 rounded-md p-1">
                        <i class="fas fa-times text-xl"></i>
                    </button>
                </div>
            </div>

            <!-- Body del modal -->
            <div class="bg-white dark:bg-gray-800 px-6 py-4">
                <form id="environmentQaForm">
                    <input type="hidden" id="environmentQaId" name="environmentQaId" value="">
                    
                    <!-- Campo Nombre -->
                    <div class="mb-4">
                        <label for="environmentQaName" class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                            Nombre <span class="text-red-500">*</span>
                        </label>
                        <input type="text" 
                               id="environmentQaName" 
                               name="environmentQaName"
                               class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-500 dark:placeholder-gray-400 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition-colors"
                               placeholder="Ingrese el nombre del ambiente"
                               maxlength="50">
                    </div>

                    <!-- Campo Descripción -->
                    <div class="mb-6">
                        <label for="environmentQaDescription" class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                            Descripción <span class="text-red-500">*</span>
                        </label>
                        <textarea id="environmentQaDescription" 
                                  name="environmentQaDescription"
                                  rows="4"
                                  class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-500 dark:placeholder-gray-400 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition-colors resize-none"
                                  placeholder="Ingrese la descripción del ambiente"
                                  maxlength="50"></textarea>
                        <div class="flex justify-end mt-1">
                            <small class="text-gray-500 dark:text-gray-400">
                                <span id="charCount">0</span>/50 caracteres
                            </small>
                        </div>
                    </div>
                </form>
            </div>

            <!-- Footer del modal -->
            <div class="bg-gray-50 dark:bg-gray-700/50 px-6 py-4 border-t border-gray-200 dark:border-gray-600">
                <div class="flex justify-end gap-3">
                    <button type="button" onclick="closeEnvironmentQa()" 
                        class="px-4 py-2 text-sm font-medium text-gray-700 dark:text-gray-300 bg-white dark:bg-gray-600 border border-gray-300 dark:border-gray-500 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-500 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 transition-colors">
                        Cancelar
                    </button>
                    <button type="button" id="saveButton" onclick="saveEnvironmentQa()" 
                        class="px-4 py-2 text-sm font-medium text-white bg-primary-600 hover:bg-primary-700 dark:bg-primary-600 dark:hover:bg-primary-700 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 transition-colors inline-flex items-center gap-2">
                        <i class="fas fa-save"></i>
                        <span id="saveButtonText">Guardar</span>
                    </button>
                    <button type="button" id="updateButton" onclick="updateEnvironmentQa()" 
                        class="px-4 py-2 text-sm font-medium text-white bg-primary-600 hover:bg-primary-700 dark:bg-primary-600 dark:hover:bg-primary-700 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 transition-colors inline-flex items-center gap-2" 
                        style="display: none;">
                        <i class="fas fa-edit"></i>
                        Actualizar
                    </button>
                </div>
            </div>
        </div>
    </div>
</div>