package com.securedocs.app.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.securedocs.app.R;
import com.securedocs.app.data.model.DocumentEntity;

import timber.log.Timber;

/**
 * DocumentAdapter - RecyclerView adapter for documents
 *
 * Features:
 * - DiffUtil for efficient updates
 * - Item click listener
 * - Favorite and more options
 *
 * @author SecureDocs Team
 */
public class DocumentAdapter extends ListAdapter<DocumentEntity, DocumentAdapter.DocumentViewHolder> {

    private final Context context;
    private final DocumentClickListener clickListener;

    public DocumentAdapter(Context context, DocumentClickListener clickListener) {
        super(new DocumentDiffCallback());
        this.context = context;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public DocumentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_document, parent, false);
        return new DocumentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DocumentViewHolder holder, int position) {
        DocumentEntity document = getItem(position);
        if (document != null) {
            holder.bind(document);
        }
    }

    /**
     * ViewHolder for document items
     */
    public class DocumentViewHolder extends RecyclerView.ViewHolder {
        private final TextView documentName;
        private final TextView documentType;
        private final TextView documentSize;
        private final ImageView documentIcon;
        private final ImageView favoriteIcon;
        private final ImageButton moreOptions;

        public DocumentViewHolder(@NonNull View itemView) {
            super(itemView);

            // Find views
            documentName = itemView.findViewById(R.id.document_name);
            documentType = itemView.findViewById(R.id.document_type);
            documentSize = itemView.findViewById(R.id.document_size);
            documentIcon = itemView.findViewById(R.id.document_icon);
            favoriteIcon = itemView.findViewById(R.id.favorite_icon);
            moreOptions = itemView.findViewById(R.id.more_options);
        }

        public void bind(DocumentEntity document) {
            try {
                // Set document name
                if (documentName != null) {
                    documentName.setText(document.name);
                }

                // Set file type
                if (documentType != null) {
                    documentType.setText(document.fileType != null ?
                            document.fileType.toUpperCase() : "UNKNOWN");
                }

                // Set file size
                if (documentSize != null) {
                    documentSize.setText(formatFileSize(document.fileSize));
                }

                // Set document icon based on type
                if (documentIcon != null) {
                    setDocumentIcon(document.fileType);
                }

                // Set favorite status
                if (favoriteIcon != null) {
                    favoriteIcon.setSelected(document.isFavorite);
                    favoriteIcon.setOnClickListener(v -> {
                        if (clickListener != null) {
                            clickListener.onFavoriteClick(document);
                        }
                    });
                }

                // Set more options button
                if (moreOptions != null) {
                    moreOptions.setOnClickListener(v -> {
                        if (clickListener != null) {
                            clickListener.onMoreOptionsClick(document, v);
                        }
                    });
                }

                // Set item click listener
                itemView.setOnClickListener(v -> {
                    if (clickListener != null) {
                        clickListener.onDocumentClick(document);
                    }
                });

            } catch (Exception e) {
                Timber.e(e, "Error binding document");
            }
        }

        private void setDocumentIcon(String fileType) {
            if (documentIcon == null) return;

            int iconRes = R.drawable.ic_document; // Default icon

            if (fileType != null) {
                switch (fileType.toLowerCase()) {
                    case "pdf":
                        iconRes = R.drawable.ic_pdf;
                        break;
                    case "image":
                        iconRes = R.drawable.ic_image;
                        break;
                    case "document":
                        iconRes = R.drawable.ic_document;
                        break;
                    case "text":
                        iconRes = R.drawable.ic_text;
                        break;
                }
            }

            documentIcon.setImageResource(iconRes);
        }

        private String formatFileSize(long bytes) {
            if (bytes <= 0) return "0 B";
            final String[] units = new String[]{"B", "KB", "MB", "GB"};
            int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
            return String.format("%.1f %s", bytes / Math.pow(1024, digitGroups),
                    units[digitGroups]);
        }
    }

    /**
     * DiffUtil callback for efficient list updates
     */
    public static class DocumentDiffCallback extends DiffUtil.ItemCallback<DocumentEntity> {
        @Override
        public boolean areItemsTheSame(@NonNull DocumentEntity oldItem, @NonNull DocumentEntity newItem) {
            return oldItem.id == newItem.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull DocumentEntity oldItem, @NonNull DocumentEntity newItem) {
            return oldItem.equals(newItem) &&
                    oldItem.isFavorite == newItem.isFavorite &&
                    oldItem.isInVault == newItem.isInVault;
        }
    }

    /**
     * Document click listener interface
     */
    public interface DocumentClickListener {
        void onDocumentClick(DocumentEntity document);
        void onFavoriteClick(DocumentEntity document);
        void onMoreOptionsClick(DocumentEntity document, View view);
    }
}

