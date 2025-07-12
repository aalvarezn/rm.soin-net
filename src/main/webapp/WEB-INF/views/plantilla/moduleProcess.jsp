<div class="row clearfix activeSection">
    <div class="col-sm-12">
        <h5 class="titulares">Modulos</h5>
    </div>

    <div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
        <div id="moduleValidator">
            <div class="col-lg-3 col-md-4 col-sm-12 col-xs-12">
                <label>Modulos</label>
                <div class="form-group m-b-0">
                    <select id="sIdModule" name="sIdModule"
                        class="form-control show-tick selectpicker" data-live-search="true"
                        data-dropup-auto="false" data-container="body">
                        <option value="">-- Seleccione una opci&oacute;n --</option>
                        <c:forEach items="${modules}" var="module">
                            <option value="${module.id }">${module.name }</option>
                        </c:forEach>
                    </select>
                    <div class="error-message" id="moduleError">
                        Por favor seleccione un módulo
                    </div>
                </div>
            </div>
            
            <div class="col-lg-3 col-md-4 col-sm-12 col-xs-12">
                <label>Procesos</label>
                <div class="form-group m-b-0">
                    <select id="sIdProcess" name="sIdProcess" disabled
                        class="form-control show-tick selectpicker" data-live-search="true"
                        data-dropup-auto="false" data-container="body">
                        <option value="">-- Seleccione una opci&oacute;n --</option>
                    </select>
                    <div class="error-message" id="processError">
                        Por favor seleccione un proceso
                    </div>
                </div>
            </div>
        </div>
        
        <div class="alig_btn" style="margin-top: 10px;">
            <button type="button" class="btn btn-primary setIcon" onclick="saveModule()">
                <span>AGREGAR</span><span><i class="material-icons m-t--2 ">add</i></span>
            </button>
            <button type="button" class="btn btn-danger setIcon" onclick="deleteAllModules()">
                <span>ELIMINAR TODOS</span><span><i class="material-icons m-t--2 ">remove</i></span>
            </button>
        </div>
        
        <div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
            <div class="table-responsive m-b-20">
                <table class="table table-bordered" id="dtModules" style="width: 100%;">
                    <thead>
                        <tr>
                            <th></th>
                            <th>M&oacute;dulo</th>
                            <th>Proceso</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                </table>
            </div>
        </div>
    </div>
</div>