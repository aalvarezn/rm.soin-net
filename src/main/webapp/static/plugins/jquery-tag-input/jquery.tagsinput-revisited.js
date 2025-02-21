/* jQuery Tags Input Revisited Plugin
 *
 * Copyright (c) Krzysztof Rusnarczyk
 * Licensed under the MIT license */

(function($) {
	var delimiter = [];
	var inputSettings = [];
	var callbacks = [];

	$.fn.addTag = function(value, options) {
	    options = jQuery.extend({
	        focus: false,
	        callback: true
	    }, options);

	    this.each(function() {
	        var id = $(this).attr('id');
	        var tagslist = $(this).val().split(_getDelimiter(delimiter[id]));
	        if (tagslist[0] === '') tagslist = [];

	        value = jQuery.trim(value);
	        var inputField = $('#' + id + '_tag');
	        var errorMessageId = id + '_error';
	        var errorMessage = $('#' + errorMessageId);

	       
	        if (errorMessage.length === 0) {
	            console.log("⚠ Creando <label> de error...");
	            $('#' + id + '_tagsinput').after(
	                '<label id="' + errorMessageId + '" class="error fieldError activeError" ' +
	                'style="color: #d32f2f; background: #ffefef; font-size: 12px; padding: 6px 10px; ' +
	                'border-radius: 5px; display: none; border: 1px solid #d32f2f; margin-top: 5px; ' +
	                'max-width: 300px; font-weight: bold; box-shadow: 0px 2px 4px rgba(0, 0, 0, 0.1);">' +
	                '❌ Ingrese un correo válido sin tildes.</label>'
	            );
	            errorMessage = $('#' + errorMessageId);
	        }

	       
	        var isValidEmail = _validateTag(value, inputSettings, tagslist, delimiter);

	        if (!isValidEmail) {  
	            errorMessage.stop(true, true).fadeIn(300).css('display', 'inline-block'); // Evita superposiciones
	            inputField.addClass('error'); 
	        } else {
	            setTimeout(function() {
	                errorMessage.stop(true, true).fadeOut(500); // Desaparece en 500ms
	            }, 200); // Pequeño delay para una transición más natural
	            inputField.removeClass('error'); 
	        }


	    
	        if (value === '') {
	            inputField.removeClass('error');
	            errorMessage.hide(); 
	            return false;
	        }
	        if ((inputSettings[id].unique && $(this).tagExist(value)) || !_validateTag(value, inputSettings[id], tagslist, delimiter[id])) {
	            inputField.addClass('error'); 
	            errorMessage.text('*El correo ingresado no es v\u00E1lido o ya se a ingresado.Por favor, aseg\u00FArate de escribirlo correctamente, con el formato adecuado (ejemplo: nombre@dominio.com).');
	            errorMessage.css('visibility', 'visible'); 
	            errorMessage.css('display', 'block'); 
	            //console.log("Mostrando mensaje de error:", errorMessage.text());
	            console.log("Mensaje de error visible:", errorMessage.is(':visible'));
	            inputField.val(''); 
	            return false;
	        }

	        
	        errorMessage.hide();
	        inputField.removeClass('error');
	        $('<span>', { class: 'tag' }).append(
	            $('<span>', { class: 'tag-text' }).text(value),
	            $('<button>', { class: 'tag-remove' }).click(function() {
	                return $('#' + id).removeTag(encodeURI(value));
	            })
	        ).insertBefore('#' + id + '_addTag');

	        tagslist.push(value);
	        inputField.val(''); 

	        if (options.focus) {
	            inputField.focus();
	        } else {
	            inputField.blur();
	        }

	        $.fn.tagsInput.updateTagsField(this, tagslist);

	        if (options.callback && callbacks[id] && callbacks[id]['onAddTag']) {
	            var f = callbacks[id]['onAddTag'];
	            f.call(this, this, value);
	        }

	        if (callbacks[id] && callbacks[id]['onChange']) {
	            var i = tagslist.length;
	            var f = callbacks[id]['onChange'];
	            f.call(this, this, value);
	        }
	    });

	    return false;
	};



	$.fn.removeTag = function(value) {
		value = decodeURI(value);
		
		this.each(function() {
			var id = $(this).attr('id');

			var old = $(this).val().split(_getDelimiter(delimiter[id]));

			$('#' + id + '_tagsinput .tag').remove();
			
			var str = '';
			for (i = 0; i < old.length; ++i) {
				if (old[i] != value) {
					str = str + _getDelimiter(delimiter[id]) + old[i];
				}
			}

			$.fn.tagsInput.importTags(this, str);

			if (callbacks[id] && callbacks[id]['onRemoveTag']) {
				var f = callbacks[id]['onRemoveTag'];
				f.call(this, this, value);
			}
		});

		return false;
	};

	$.fn.tagExist = function(val) {
		var id = $(this).attr('id');
		var tagslist = $(this).val().split(_getDelimiter(delimiter[id]));
		return (jQuery.inArray(val, tagslist) >= 0);
	};

	$.fn.importTags = function(str) {
		var id = $(this).attr('id');
		$('#' + id + '_tagsinput .tag').remove();
		$.fn.tagsInput.importTags(this, str);
	};

	$.fn.tagsInput = function(options) {
		var settings = jQuery.extend({
			interactive: true,
			placeholder: 'Ingresar texto',
			minChars: 0,
			maxChars: null,
			limit: null,
			validationPattern: null,
			width: 'auto',
			height: 'auto',
			autocomplete: null,
			hide: true,
			delimiter: ',',
			unique: true,
			removeWithBackspace: true
		}, options);

		var uniqueIdCounter = 0;

		this.each(function() {
			if (typeof $(this).data('tagsinput-init') !== 'undefined') return;

			$(this).data('tagsinput-init', true);

			if (settings.hide) $(this).hide();
			
			var id = $(this).attr('id');
			if (!id || _getDelimiter(delimiter[$(this).attr('id')])) {
				id = $(this).attr('id', 'tags' + new Date().getTime() + (++uniqueIdCounter)).attr('id');
			}

			var data = jQuery.extend({
				pid: id,
				real_input: '#' + id,
				holder: '#' + id + '_tagsinput',
				input_wrapper: '#' + id + '_addTag',
				fake_input: '#' + id + '_tag'
			}, settings);

			delimiter[id] = data.delimiter;
			inputSettings[id] = {
				minChars: settings.minChars,
				maxChars: settings.maxChars,
				limit: settings.limit,
				validationPattern: settings.validationPattern,
				unique: settings.unique
			};

			if (settings.onAddTag || settings.onRemoveTag || settings.onChange) {
				callbacks[id] = [];
				callbacks[id]['onAddTag'] = settings.onAddTag;
				callbacks[id]['onRemoveTag'] = settings.onRemoveTag;
				callbacks[id]['onChange'] = settings.onChange;
			}

			var markup = $('<div>', {id: id + '_tagsinput', class: 'tagsinput'}).append(
				$('<div>', {id: id + '_addTag'}).append(
					settings.interactive ? $('<input>', {id: id + '_tag', class: 'tag-input', value: '', placeholder: settings.placeholder}) : null
				)
			);

			$(markup).insertAfter(this);

			$(data.holder).css('width', settings.width);
			$(data.holder).css('min-height', settings.height);
			$(data.holder).css('height', settings.height);

			if ($(data.real_input).val() !== '') {
				$.fn.tagsInput.importTags($(data.real_input), $(data.real_input).val());
			}
			
			
			if (!settings.interactive) return;
			
			$(data.fake_input).val('');
			$(data.fake_input).data('pasted', false);
			
			$(data.fake_input).on('focus', data, function(event) {
				$(data.holder).addClass('focus');
				
				if ($(this).val() === '') {
					$(this).removeClass('error');
				}
			});
			
			$(data.fake_input).on('blur', data, function(event) {
				$(data.holder).removeClass('focus');
			});

			if (settings.autocomplete !== null && jQuery.ui.autocomplete !== undefined) {
				$(data.fake_input).autocomplete(settings.autocomplete);
				$(data.fake_input).on('autocompleteselect', data, function(event, ui) {
					$(event.data.real_input).addTag(ui.item.value, {
						focus: true,
						unique: settings.unique
					});
					
					return false;
				});
				
				$(data.fake_input).on('keypress', data, function(event) {
					if (_checkDelimiter(event)) {
						$(this).autocomplete("close");
					}
				});
			} else {
				$(data.fake_input).on('blur', data, function(event) {
					$(event.data.real_input).addTag($(event.data.fake_input).val(), {
						focus: true,
						unique: settings.unique
					});
					
					return false;
				});
			}
			
			// If a user types a delimiter create a new tag
			$(data.fake_input).on('keypress', data, function(event) {
				if (_checkDelimiter(event)) {
					event.preventDefault();
					
					$(event.data.real_input).addTag($(event.data.fake_input).val(), {
						focus: true,
						unique: settings.unique
					});
					
					return false;
				}
			});
			
			$(data.fake_input).on('paste', function () {
				$(this).data('pasted', true);
			});
			
			// If a user pastes the text check if it shouldn't be splitted into tags
			$(data.fake_input).on('input', data, function(event) {
				if (!$(this).data('pasted')) return;
				
				$(this).data('pasted', false);
				
				var value = $(event.data.fake_input).val();
				
				value = value.replace(/\n/g, '');
				value = value.replace(/\s/g, '');
				
				var tags = _splitIntoTags(event.data.delimiter, value);
				
				if (tags.length > 1) {
					for (var i = 0; i < tags.length; ++i) {
						$(event.data.real_input).addTag(tags[i], {
							focus: true,
							unique: settings.unique
						});
					}
					
					return false;
				}
			});
			
			// Deletes last tag on backspace
			data.removeWithBackspace && $(data.fake_input).on('keydown', function(event) {
				if (event.keyCode == 8 && $(this).val() === '') {
					 event.preventDefault();
					 var lastTag = $(this).closest('.tagsinput').find('.tag:last > span').text();
					 var id = $(this).attr('id').replace(/_tag$/, '');
					 $('#' + id).removeTag(encodeURI(lastTag));
					 $(this).trigger('focus');
				}
			});

			// Removes the error class when user changes the value of the fake input
			$(data.fake_input).keydown(function(event) {
				// enter, alt, shift, esc, ctrl and arrows keys are ignored
				if (jQuery.inArray(event.keyCode, [13, 37, 32, 38, 39, 40, 27, 16, 17, 18, 225]) === -1) {
					$(this).removeClass('error');
				}
			});
		});

		return this;
	};
	
	$.fn.tagsInput.updateTagsField = function(obj, tagslist) {
		var id = $(obj).attr('id');
		$(obj).val(tagslist.join(_getDelimiter(delimiter[id])));
	};

	$.fn.tagsInput.importTags = function(obj, val) {
		$(obj).val('');
		
		var id = $(obj).attr('id');
		var tags = _splitIntoTags(delimiter[id], val); 
		
		for (i = 0; i < tags.length; ++i) {
			$(obj).addTag(tags[i], {
				focus: false,
				callback: false
			});
		}
		
		if (callbacks[id] && callbacks[id]['onChange']) {
			var f = callbacks[id]['onChange'];
			f.call(obj, obj, tags);
		}
	};
	
	var _getDelimiter = function(delimiter) {
		if (typeof delimiter === 'undefined') {
			return delimiter;
		} else if (typeof delimiter === 'string') {
			return delimiter;
		} else {
			return delimiter[0];
		}
	};
	
	var _validateTag = function(value, inputSettings, tagslist, delimiter) {
	    var result = true;

	    // Verificar si el valor está vacío
	    if (value === '') result = false;
	    if (value.length < inputSettings.minChars) result = false; // Longitud mínima de caracteres
	    if (inputSettings.maxChars !== null && value.length > inputSettings.maxChars) result = false;
	    if (inputSettings.limit !== null && tagslist.length >= inputSettings.limit) result = false;

	    // Verificar que el valor contiene el símbolo '@'
	    if (!value.includes('@')) {
	        result = false;
	        return result;
	    }

	    // Separar el correo en partes antes y después del '@'
	    var emailParts = value.split('@');
	    if (emailParts.length > 1 && emailParts[0].length < 3) {
	        result = false; // Nombre de usuario antes del '@' debe tener al menos 3 caracteres
	    }
	    
	    if (value.startsWith('.')) {
	        //console.log("El correo no puede empezar con un punto (.)");
	        result = false;
	    }
	    if (/^[\.\-\/_]/.test(value)) {
	        //console.log("El correo no puede empezar con '.', '-' o '/'.");
	        result = false;
	    }
	   
	    var emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
	    // Verificar si contiene tildes o no es un email válido
	    if (!emailPattern.test(value) || /[áéíóúÁÉÍÓÚ]/.test(value)) {
	        console.log("⚠ El correo contiene caracteres no válidos (tildes).");
	        result = false;
	    }

	    var validDomains = ['gmail.com', 'yahoo.com', 'hotmail.com']; // Lista de dominios válidos
	    var domain = emailParts[1].toLowerCase();

	   
	    if (!validDomains.includes(domain)) {
	        result = false;
	    }

	    if (typeof delimiter === 'string') {
	        if (value.indexOf(delimiter) > -1) result = false;
	    } else {
	        $.each(delimiter, function(index, _delimiter) {
	            if (value.indexOf(_delimiter) > -1) {
	                result = false;
	                return false;
	            }
	        });
	    }

	    return result;
	};


	var _checkDelimiter = function(event) {
		var found = false;
		if (event.which === 13 || event.which === 32) {
			return true;
		}

		if (typeof event.data.delimiter === 'string') {
			if (event.which === event.data.delimiter.charCodeAt(0)) {
				found = true;
			}
		} else {
			$.each(event.data.delimiter, function(index, delimiter) {
				if (event.which === delimiter.charCodeAt(0)) {
					found = true;
				}
			});
		}
		
		return found;
	 };
	 
	 var _splitIntoTags = function(delimiter, value) {
		 if (value === '') return [];
		 
		 if (typeof delimiter === 'string') {
			 return value.split(delimiter);
		 } else {
			 var tmpDelimiter = '∞';
			 var text = value;
			 
			 $.each(delimiter, function(index, _delimiter) {
				 text = text.split(_delimiter).join(tmpDelimiter);
			 });
			 
			 return text.split(tmpDelimiter);
		 }
		 
		 return [];
	 };
})(jQuery);
