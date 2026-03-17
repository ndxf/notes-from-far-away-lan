import { motion } from 'framer-motion';
import { Plus } from 'lucide-react';

interface Props {
  onClick: () => void;
}

export default function FAB({ onClick }: Props) {
  return (
    <motion.div
      initial={{ scale: 0, opacity: 0 }}
      animate={{ scale: 1, opacity: 1 }}
      exit={{ scale: 0, opacity: 0 }}
      transition={{ duration: 0.25, ease: [0.34, 1.56, 0.64, 1] }}
      className="fixed bottom-6 right-6 z-20"
    >
      {/* Pulse ring */}
      <motion.div
        className="absolute inset-0 rounded-full pointer-events-none"
        animate={{
          scale: [1, 1.5, 1],
          opacity: [0.4, 0, 0.4],
        }}
        transition={{ duration: 2.4, repeat: Infinity, ease: 'easeInOut' }}
        style={{ background: 'var(--accent-primary)' }}
      />

      {/* Button */}
      <motion.button
        whileHover={{ scale: 1.08 }}
        whileTap={{ scale: 0.93 }}
        onClick={onClick}
        aria-label="Create new note"
        className="relative w-14 h-14 rounded-full flex items-center justify-center text-white font-bold"
        style={{
          background: 'linear-gradient(135deg, var(--accent-primary), var(--accent-secondary))',
          boxShadow: 'var(--shadow-fab)',
        }}
      >
        <Plus size={24} strokeWidth={2.5} />
      </motion.button>
    </motion.div>
  );
}
